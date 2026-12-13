package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import tools.jackson.databind.DeserializationFeature;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.config.AsientoSueldosJobProperties;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.AsientoSueldosException;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.AsientoSueldosException.Codigo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ErrorAsientoSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EstadoAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EtapaAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.InicioAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.AsientoSueldosJobUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AsientoSueldosJobRepository;

/**
 * Ciclo de vida del job de generación de imputaciones individuales: crear, reclamar, completar,
 * fallar, reintentar, recuperar vencidos y purgar. Cada paso es una transacción corta.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AsientoSueldosJobService implements AsientoSueldosJobUseCase {

    private static final String JOB_EN_CURSO = "JOB_EN_CURSO";
    private static final JsonMapper JSON = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build();

    private final AsientoSueldosJobRepository repository;
    private final AsientoSueldosJobProperties properties;

    @Override
    public synchronized InicioAsientoSueldosJob crear(Integer anho, Integer mes, Long usuarioId,
            String usuarioLogin) {
        if (anho == null || anho < 2000 || anho > 2100 || mes == null || mes < 1 || mes > 12) {
            throw new AsientoSueldosException(Codigo.DATOS_INVALIDOS, "Período inválido");
        }
        Optional<AsientoSueldosJob> activo = repository.findActivo(anho, mes);
        if (activo.isPresent()) {
            return InicioAsientoSueldosJob.noIniciado(JOB_EN_CURSO, activo.get());
        }
        AsientoSueldosJob job = AsientoSueldosJob.builder()
                .jobId(UUID.randomUUID().toString())
                .estado(EstadoAsientoSueldosJob.PENDIENTE)
                .etapa(EtapaAsientoSueldosJob.ENCOLADO)
                .anho(anho)
                .mes(mes)
                .totalLegajos(0)
                .procesados(0)
                .intentos(0)
                .usuarioId(usuarioId)
                .usuarioLogin(recortar(usuarioLogin, 50))
                .build();
        return InicioAsientoSueldosJob.iniciado(repository.save(job));
    }

    @Transactional
    public Optional<AsientoSueldosJob> reclamarSiguiente() {
        return repository.claimNextPending().map(job -> {
            LocalDateTime ahora = ahora();
            job.setEstado(EstadoAsientoSueldosJob.EN_PROCESO);
            job.setEtapa(EtapaAsientoSueldosJob.ENCOLADO);
            job.setHeartbeat(ahora);
            if (job.getIniciado() == null) {
                job.setIniciado(ahora);
            }
            job.setIntentos(job.getIntentos() + 1);
            job.setMensaje(null);
            return repository.save(job);
        });
    }

    @Transactional
    public void completar(String jobId, List<ErrorAsientoSueldos> errores) {
        AsientoSueldosJob job = repository.findById(jobId)
                .orElseThrow(() -> new AsientoSueldosException(Codigo.JOB_ESTADO, "Job inexistente " + jobId));
        LocalDateTime ahora = ahora();
        job.setEstado(EstadoAsientoSueldosJob.COMPLETADO);
        job.setEtapa(EtapaAsientoSueldosJob.FINALIZANDO);
        job.setProcesados(job.getTotalLegajos());
        job.setErroresJson(serializar(errores));
        job.setFinalizado(ahora);
        job.setHeartbeat(ahora);
        job.setMensaje(null);
        repository.save(job);
    }

    @Transactional
    public void error(String jobId, String mensaje) {
        repository.findById(jobId).ifPresent(job -> {
            LocalDateTime ahora = ahora();
            job.setEstado(EstadoAsientoSueldosJob.ERROR);
            job.setMensaje(recortar(mensaje, 500));
            job.setFinalizado(ahora);
            job.setHeartbeat(ahora);
            repository.save(job);
        });
    }

    @Transactional
    public int recuperarVencidos(long minutos) {
        return repository.marcarErrorProcesosVencidos(ahora().minusMinutes(minutos),
                "Proceso interrumpido; reintentar");
    }

    @Transactional
    public int resetOnStartup() {
        return repository.marcarErrorProcesosEnCurso(
                "El servicio se reinició durante el proceso; reintentar");
    }

    @Transactional
    public int purgar(int diasJob) {
        return repository.deleteFinalizadosBefore(ahora().minusDays(diasJob));
    }

    @Override
    @Transactional
    public synchronized AsientoSueldosJob reintentar(String jobId) {
        AsientoSueldosJob job = repository.findById(jobId)
                .orElseThrow(() -> new AsientoSueldosException(Codigo.JOB_ESTADO, "Job inexistente " + jobId));
        if (job.getEstado() == EstadoAsientoSueldosJob.COMPLETADO) {
            throw new AsientoSueldosException(Codigo.JOB_ESTADO, "El job ya está completado");
        }
        if (job.getEstado() == EstadoAsientoSueldosJob.PENDIENTE) {
            throw new AsientoSueldosException(Codigo.JOB_ESTADO, "El job ya está pendiente");
        }
        if (job.getEstado() == EstadoAsientoSueldosJob.CANCELADO) {
            throw new AsientoSueldosException(Codigo.JOB_ESTADO, "El job está cancelado");
        }
        if (job.getEstado() == EstadoAsientoSueldosJob.EN_PROCESO && !vencido(job)) {
            throw new AsientoSueldosException(Codigo.JOB_ESTADO, "El job está en proceso");
        }
        Optional<AsientoSueldosJob> activo = repository.findActivo(job.getAnho(), job.getMes());
        if (activo.isPresent() && !activo.get().getJobId().equals(jobId)) {
            throw new AsientoSueldosException(Codigo.JOB_EN_CURSO,
                    "Ya hay un job activo para el período");
        }
        job.setEstado(EstadoAsientoSueldosJob.PENDIENTE);
        job.setEtapa(EtapaAsientoSueldosJob.ENCOLADO);
        job.setMensaje(null);
        job.setFinalizado(null);
        job.setHeartbeat(null);
        return repository.save(job);
    }

    @Override
    @Transactional
    public void cancelar(String jobId) {
        AsientoSueldosJob job = repository.findById(jobId)
                .orElseThrow(() -> new AsientoSueldosException(Codigo.JOB_ESTADO, "Job inexistente " + jobId));
        if (job.getEstado() != EstadoAsientoSueldosJob.PENDIENTE) {
            throw new AsientoSueldosException(Codigo.JOB_ESTADO, "Sólo se puede cancelar un job pendiente");
        }
        LocalDateTime ahora = ahora();
        job.setEstado(EstadoAsientoSueldosJob.CANCELADO);
        job.setFinalizado(ahora);
        job.setHeartbeat(ahora);
        repository.save(job);
    }

    @Override
    public Optional<AsientoSueldosJob> findById(String jobId) {
        return repository.findById(jobId);
    }

    @Override
    public List<AsientoSueldosJob> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findTop20ByPeriodo(anho, mes);
    }

    public List<ErrorAsientoSueldos> errores(String jobId) {
        AsientoSueldosJob job = repository.findById(jobId)
                .orElseThrow(() -> new AsientoSueldosException(Codigo.JOB_ESTADO, "Job inexistente " + jobId));
        if (job.getErroresJson() == null || job.getErroresJson().isBlank()) {
            return List.of();
        }
        try {
            return JSON.readValue(job.getErroresJson(), new TypeReference<List<ErrorAsientoSueldos>>() {
            });
        } catch (JacksonException e) {
            log.warn("No se pudieron leer los errores del job {}: {}", jobId, e.getMessage());
            return List.of();
        }
    }

    private boolean vencido(AsientoSueldosJob job) {
        return job.getHeartbeat() == null
                || job.getHeartbeat().isBefore(ahora().minusMinutes(properties.getStaleMinutes()));
    }

    private static String serializar(List<ErrorAsientoSueldos> errores) {
        try {
            return JSON.writeValueAsString(errores == null ? List.of() : errores);
        } catch (JacksonException e) {
            throw new AsientoSueldosException(Codigo.JOB_ESTADO, "No se pudieron serializar los errores");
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
