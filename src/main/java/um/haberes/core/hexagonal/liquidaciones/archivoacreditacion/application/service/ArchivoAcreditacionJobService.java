package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service;

import tools.jackson.databind.DeserializationFeature;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionJobEstadoException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionJobNoEncontradoException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ContenidoArchivoAcreditacionNoDisponibleException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ContenidoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EstadoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EtapaArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.InicioArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.RechazoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.ConsultarArchivoAcreditacionJobUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.CrearArchivoAcreditacionJobUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.ReintentarArchivoAcreditacionJobUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ArchivoAcreditacionJobRepository;

/**
 * Ciclo de vida del job de archivo de acreditación: crear, reclamar, completar, fallar,
 * reintentar, recuperar vencidos y purgar. Cada paso es una transacción corta.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ArchivoAcreditacionJobService implements CrearArchivoAcreditacionJobUseCase,
        ConsultarArchivoAcreditacionJobUseCase, ReintentarArchivoAcreditacionJobUseCase {

    private static final String JOB_EN_CURSO = "JOB_EN_CURSO";
    private static final JsonMapper JSON = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build();

    private final ArchivoAcreditacionJobRepository repository;
    private final TransactionOperations transaction;

    @Value("${haberes.acreditacion-archivo.job.stale-minutes:15}")
    private long staleMinutes;

    @Override
    public synchronized InicioArchivoAcreditacionJob crear(BancoArchivoAcreditacion banco,
            ArchivoAcreditacionFiltro filtro, Long usuarioId, String usuarioLogin) {
        validar(filtro, banco);
        Integer anho = filtro.getAnho();
        Integer mes = filtro.getMes();
        String salida = normalizarSalida(filtro.getSalida());
        int dependenciaId = nvl(filtro.getDependenciaId());
        int codigoId = nvl(filtro.getCodigoId());
        boolean completo = "T".equals(salida) && dependenciaId == 0 && codigoId == 0;

        Optional<ArchivoAcreditacionJob> activo = repository.findActivo(anho, mes, banco);
        if (activo.isPresent()) {
            return InicioArchivoAcreditacionJob.noIniciado(JOB_EN_CURSO, activo.get());
        }

        ArchivoAcreditacionJob job = ArchivoAcreditacionJob.builder()
                .jobId(UUID.randomUUID().toString())
                .banco(banco)
                .estado(EstadoArchivoAcreditacionJob.PENDIENTE)
                .etapa(EtapaArchivoAcreditacionJob.ENCOLADO)
                .anho(anho)
                .mes(mes)
                .fechaPago(filtro.getFechaPago())
                .numEnvio(filtro.getNumEnvio() == null || filtro.getNumEnvio() <= 0 ? 1 : filtro.getNumEnvio())
                .salida(salida)
                .dependenciaId(dependenciaId)
                .codigoId(codigoId)
                .cci(Boolean.TRUE.equals(filtro.getCci()))
                .completo(completo)
                .totalLegajos(0)
                .procesados(0)
                .intentos(0)
                .usuarioId(usuarioId)
                .usuarioLogin(recortar(usuarioLogin, 50))
                .build();
        return InicioArchivoAcreditacionJob.iniciado(repository.save(job));
    }

    public Optional<ArchivoAcreditacionJob> reclamarSiguiente() {
        return transaction.execute(status -> repository.claimNextPending().map(job -> {
            LocalDateTime ahora = ahora();
            job.setEstado(EstadoArchivoAcreditacionJob.EN_PROCESO);
            job.setEtapa(EtapaArchivoAcreditacionJob.ENCOLADO);
            job.setHeartbeat(ahora);
            if (job.getIniciado() == null) {
                job.setIniciado(ahora);
            }
            job.setIntentos(job.getIntentos() + 1);
            job.setMensaje(null);
            return repository.save(job);
        }));
    }

    public void completar(String jobId, ArchivoAcreditacion archivo) {
        transaction.executeWithoutResult(status -> {
            ArchivoAcreditacionJob job = repository.findById(jobId)
                    .orElseThrow(() -> new ArchivoAcreditacionJobNoEncontradoException(jobId));
            LocalDateTime ahora = ahora();
            String hash = sha256(archivo.getContenido());
            job.setEstado(EstadoArchivoAcreditacionJob.COMPLETADO);
            job.setEtapa(EtapaArchivoAcreditacionJob.GUARDANDO);
            job.setCantidad(archivo.getCantidad());
            job.setTotal(archivo.getTotal());
            job.setNombreArchivo(archivo.getNombreArchivo());
            job.setHashSha256(hash);
            job.setRechazosJson(serializarRechazos(archivo.getRechazos()));
            job.setProcesados(job.getTotalLegajos());
            job.setFinalizado(ahora);
            job.setHeartbeat(ahora);
            job.setMensaje(null);
            repository.save(job);
            repository.saveContenido(jobId, archivo.getContenido(), archivo.getNombreArchivo(), hash);
        });
    }

    public void error(String jobId, String mensaje) {
        transaction.executeWithoutResult(status -> repository.findById(jobId).ifPresent(job -> {
            LocalDateTime ahora = ahora();
            job.setEstado(EstadoArchivoAcreditacionJob.ERROR);
            job.setMensaje(recortar(mensaje, 500));
            job.setFinalizado(ahora);
            job.setHeartbeat(ahora);
            repository.save(job);
        }));
    }

    public int recuperarVencidos(long minutos) {
        return repository.marcarErrorProcesosVencidos(ahora().minusMinutes(minutos),
                "Proceso interrumpido; reintentar");
    }

    public int resetOnStartup() {
        return repository.marcarErrorProcesosEnCurso(
                "El servicio se reinició durante el proceso; reintentar");
    }

    public int purgar(int diasContenido, int diasJob) {
        repository.deleteContenidoBefore(ahora().minusDays(diasContenido));
        return repository.deleteFinalizadosBefore(ahora().minusDays(diasJob));
    }

    @Override
    public synchronized ArchivoAcreditacionJob reintentar(String jobId) {
        return transaction.execute(status -> {
            ArchivoAcreditacionJob job = repository.findById(jobId)
                    .orElseThrow(() -> new ArchivoAcreditacionJobNoEncontradoException(jobId));
            if (job.getEstado() == EstadoArchivoAcreditacionJob.COMPLETADO) {
                throw new ArchivoAcreditacionJobEstadoException("El job ya está completado");
            }
            if (job.getEstado() == EstadoArchivoAcreditacionJob.PENDIENTE) {
                throw new ArchivoAcreditacionJobEstadoException("El job ya está pendiente");
            }
            if (job.getEstado() == EstadoArchivoAcreditacionJob.CANCELADO) {
                throw new ArchivoAcreditacionJobEstadoException("El job está cancelado");
            }
            if (job.getEstado() == EstadoArchivoAcreditacionJob.EN_PROCESO && !vencido(job)) {
                throw new ArchivoAcreditacionJobEstadoException("El job está en proceso");
            }
            Optional<ArchivoAcreditacionJob> activo = repository.findActivo(job.getAnho(), job.getMes(),
                    job.getBanco());
            if (activo.isPresent() && !activo.get().getJobId().equals(jobId)) {
                throw new ArchivoAcreditacionJobEstadoException(
                        "Ya hay un job activo para el período y banco");
            }
            job.setEstado(EstadoArchivoAcreditacionJob.PENDIENTE);
            job.setEtapa(EtapaArchivoAcreditacionJob.ENCOLADO);
            job.setMensaje(null);
            job.setFinalizado(null);
            job.setHeartbeat(null);
            return repository.save(job);
        });
    }

    @Override
    public void cancelar(String jobId) {
        transaction.executeWithoutResult(status -> {
            ArchivoAcreditacionJob job = repository.findById(jobId)
                    .orElseThrow(() -> new ArchivoAcreditacionJobNoEncontradoException(jobId));
            if (job.getEstado() != EstadoArchivoAcreditacionJob.PENDIENTE) {
                throw new ArchivoAcreditacionJobEstadoException("Sólo se puede cancelar un job pendiente");
            }
            LocalDateTime ahora = ahora();
            job.setEstado(EstadoArchivoAcreditacionJob.CANCELADO);
            job.setFinalizado(ahora);
            job.setHeartbeat(ahora);
            repository.save(job);
        });
    }

    @Override
    public Optional<ArchivoAcreditacionJob> findById(String jobId) {
        return repository.findById(jobId);
    }

    @Override
    public List<ArchivoAcreditacionJob> findAllByPeriodo(Integer anho, Integer mes, BancoArchivoAcreditacion banco) {
        return repository.findAllByPeriodo(anho, mes, banco);
    }

    @Override
    public ContenidoArchivoAcreditacion contenido(String jobId) {
        return repository.findContenido(jobId)
                .orElseThrow(() -> new ContenidoArchivoAcreditacionNoDisponibleException(jobId));
    }

    @Override
    public boolean contenidoDisponible(String jobId) {
        return repository.existsContenido(jobId);
    }

    @Override
    public List<RechazoAcreditacion> rechazos(String jobId) {
        ArchivoAcreditacionJob job = repository.findById(jobId)
                .orElseThrow(() -> new ArchivoAcreditacionJobNoEncontradoException(jobId));
        if (job.getRechazosJson() == null || job.getRechazosJson().isBlank()) {
            return List.of();
        }
        try {
            return JSON.readValue(job.getRechazosJson(), new TypeReference<List<RechazoAcreditacion>>() {
            });
        } catch (JacksonException e) {
            log.warn("No se pudieron leer los rechazos del job {}: {}", jobId, e.getMessage());
            return List.of();
        }
    }

    @Override
    public boolean existeActivo(Integer anho, Integer mes) {
        return repository.existsActivo(anho, mes, BancoArchivoAcreditacion.SANTANDER)
                || repository.existsActivo(anho, mes, BancoArchivoAcreditacion.OTROS_BANCOS);
    }

    private boolean vencido(ArchivoAcreditacionJob job) {
        return job.getHeartbeat() == null || job.getHeartbeat().isBefore(ahora().minusMinutes(staleMinutes));
    }

    private static void validar(ArchivoAcreditacionFiltro filtro, BancoArchivoAcreditacion banco) {
        if (banco == null) {
            throw new IllegalArgumentException("Debe indicar el banco");
        }
        if (filtro == null || filtro.getAnho() == null || filtro.getMes() == null) {
            throw new ArchivoAcreditacionException("Debe indicar año y mes");
        }
        if (filtro.getMes() < 1 || filtro.getMes() > 12) {
            throw new ArchivoAcreditacionException("Mes inválido");
        }
        if (filtro.getFechaPago() == null) {
            throw new ArchivoAcreditacionException("Debe indicar la fecha de pago");
        }
        if (Boolean.TRUE.equals(filtro.getIndividual())) {
            throw new ArchivoAcreditacionException("El job es sólo para la generación masiva");
        }
    }

    private static String normalizarSalida(String salida) {
        if (salida == null) {
            return "T";
        }
        return switch (salida.toUpperCase()) {
            case "A", "D" -> salida.toUpperCase();
            default -> "T";
        };
    }

    private static int nvl(Integer valor) {
        return valor == null ? 0 : valor;
    }

    private static String serializarRechazos(List<RechazoAcreditacion> rechazos) {
        try {
            return JSON.writeValueAsString(rechazos == null ? List.of() : rechazos);
        } catch (JacksonException e) {
            throw new ArchivoAcreditacionException("No se pudieron serializar los rechazos");
        }
    }

    private static String sha256(byte[] contenido) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(contenido));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No está disponible SHA-256", e);
        }
    }

    private static LocalDateTime ahora() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }

    private static String recortar(String texto, int maximo) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= maximo ? texto : texto.substring(0, maximo);
    }
}
