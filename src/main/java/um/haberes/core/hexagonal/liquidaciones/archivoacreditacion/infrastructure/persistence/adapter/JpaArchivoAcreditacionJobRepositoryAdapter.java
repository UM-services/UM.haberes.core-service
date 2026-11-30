package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.adapter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ContenidoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EstadoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ArchivoAcreditacionJobRepository;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.entity.ArchivoAcreditacionContenidoEntity;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.entity.ArchivoAcreditacionJobEntity;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.mapper.ArchivoAcreditacionJobMapper;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.repository.JpaArchivoAcreditacionContenidoRepository;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.repository.JpaArchivoAcreditacionJobRepository;

@Component
@RequiredArgsConstructor
public class JpaArchivoAcreditacionJobRepositoryAdapter implements ArchivoAcreditacionJobRepository {

    private static final List<EstadoArchivoAcreditacionJob> ACTIVOS = List.of(
            EstadoArchivoAcreditacionJob.PENDIENTE,
            EstadoArchivoAcreditacionJob.EN_PROCESO);
    private static final List<EstadoArchivoAcreditacionJob> FINALIZADOS = List.of(
            EstadoArchivoAcreditacionJob.COMPLETADO,
            EstadoArchivoAcreditacionJob.ERROR,
            EstadoArchivoAcreditacionJob.CANCELADO);

    private final JpaArchivoAcreditacionJobRepository jobRepository;
    private final JpaArchivoAcreditacionContenidoRepository contenidoRepository;
    private final ArchivoAcreditacionJobMapper mapper;

    @Override
    public ArchivoAcreditacionJob save(ArchivoAcreditacionJob job) {
        return mapper.toDomain(jobRepository.save(mapper.toEntity(job)));
    }

    @Override
    public Optional<ArchivoAcreditacionJob> findById(String jobId) {
        return jobRepository.findById(jobId).map(mapper::toDomain);
    }

    @Override
    public List<ArchivoAcreditacionJob> findAllByPeriodo(Integer anho, Integer mes, BancoArchivoAcreditacion banco) {
        return jobRepository.findTop20ByAnhoAndMesAndBancoOrderByCreatedDesc(anho, mes, banco).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<ArchivoAcreditacionJob> findActivo(Integer anho, Integer mes, BancoArchivoAcreditacion banco) {
        return jobRepository.findFirstByAnhoAndMesAndBancoAndEstadoInOrderByCreatedDesc(anho, mes, banco, ACTIVOS)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsActivo(Integer anho, Integer mes, BancoArchivoAcreditacion banco) {
        return jobRepository.existsByAnhoAndMesAndBancoAndEstadoIn(anho, mes, banco, ACTIVOS);
    }

    @Override
    public Optional<ArchivoAcreditacionJob> claimNextPending() {
        return jobRepository.findFirstByEstadoOrderByCreatedAsc(EstadoArchivoAcreditacionJob.PENDIENTE)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<ArchivoAcreditacionJob> findUltimoCompletadoCompleto(Integer anho, Integer mes,
            LocalDate fechaPago, BancoArchivoAcreditacion banco) {
        return jobRepository
                .findFirstByAnhoAndMesAndFechaPagoAndBancoAndCompletoTrueAndEstadoOrderByFinalizadoDesc(
                        anho, mes, fechaPago.atStartOfDay(), banco, EstadoArchivoAcreditacionJob.COMPLETADO)
                .map(mapper::toDomain);
    }

    @Override
    public void saveContenido(String jobId, byte[] contenido, String nombreArchivo, String hashSha256) {
        contenidoRepository.save(ArchivoAcreditacionContenidoEntity.builder()
                .jobId(jobId)
                .nombreArchivo(nombreArchivo)
                .contenido(contenido)
                .hashSha256(hashSha256)
                .build());
    }

    @Override
    public Optional<ContenidoArchivoAcreditacion> findContenido(String jobId) {
        return contenidoRepository.findByJobId(jobId).map(mapper::toDomain);
    }

    @Override
    public boolean existsContenido(String jobId) {
        return contenidoRepository.existsByJobId(jobId);
    }

    @Override
    public void deleteContenidoBefore(LocalDateTime limite) {
        contenidoRepository.deleteAllByCreatedBefore(limite);
    }

    @Override
    public int deleteFinalizadosBefore(LocalDateTime limite) {
        List<ArchivoAcreditacionJobEntity> viejos = jobRepository
                .findAllByEstadoInAndFinalizadoBefore(FINALIZADOS, limite);
        jobRepository.deleteAll(viejos);
        return viejos.size();
    }

    @Override
    public int marcarErrorProcesosVencidos(LocalDateTime heartbeatLimite, String mensaje) {
        List<ArchivoAcreditacionJobEntity> vencidos = jobRepository
                .findAllByEstadoAndHeartbeatBefore(EstadoArchivoAcreditacionJob.EN_PROCESO, heartbeatLimite);
        LocalDateTime ahora = ahora();
        vencidos.forEach(job -> {
            job.setEstado(EstadoArchivoAcreditacionJob.ERROR);
            job.setMensaje(recortar(mensaje, 500));
            job.setFinalizado(ahora);
            job.setHeartbeat(ahora);
        });
        jobRepository.saveAll(vencidos);
        return vencidos.size();
    }

    @Override
    public int marcarErrorProcesosEnCurso(String mensaje) {
        List<ArchivoAcreditacionJobEntity> enCurso = jobRepository
                .findAllByEstado(EstadoArchivoAcreditacionJob.EN_PROCESO);
        LocalDateTime ahora = ahora();
        enCurso.forEach(job -> {
            job.setEstado(EstadoArchivoAcreditacionJob.ERROR);
            job.setMensaje(recortar(mensaje, 500));
            job.setFinalizado(ahora);
            job.setHeartbeat(ahora);
        });
        jobRepository.saveAll(enCurso);
        return enCurso.size();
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
