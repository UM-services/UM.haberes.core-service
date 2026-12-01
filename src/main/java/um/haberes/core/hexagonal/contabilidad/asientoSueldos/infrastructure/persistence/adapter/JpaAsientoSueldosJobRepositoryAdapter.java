package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.adapter;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EstadoAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AsientoSueldosJobRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.AsientoSueldosJobEntity;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.mapper.AsientoSueldosJobMapper;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository.JpaAsientoSueldosJobRepository;

@Component
@RequiredArgsConstructor
public class JpaAsientoSueldosJobRepositoryAdapter implements AsientoSueldosJobRepository {

    private static final List<EstadoAsientoSueldosJob> ACTIVOS = List.of(
            EstadoAsientoSueldosJob.PENDIENTE,
            EstadoAsientoSueldosJob.EN_PROCESO);
    private static final List<EstadoAsientoSueldosJob> FINALIZADOS = List.of(
            EstadoAsientoSueldosJob.COMPLETADO,
            EstadoAsientoSueldosJob.ERROR,
            EstadoAsientoSueldosJob.CANCELADO);

    private final JpaAsientoSueldosJobRepository repository;
    private final AsientoSueldosJobMapper mapper;

    @Override
    public AsientoSueldosJob save(AsientoSueldosJob job) {
        return mapper.toDomain(repository.save(mapper.toEntity(job)));
    }

    @Override
    public Optional<AsientoSueldosJob> findById(String jobId) {
        return repository.findById(jobId).map(mapper::toDomain);
    }

    @Override
    public Optional<AsientoSueldosJob> findActivo(Integer anho, Integer mes) {
        return repository.findFirstByAnhoAndMesAndEstadoInOrderByCreatedDesc(anho, mes, ACTIVOS)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsActivo(Integer anho, Integer mes) {
        return repository.existsByAnhoAndMesAndEstadoIn(anho, mes, ACTIVOS);
    }

    @Override
    public Optional<AsientoSueldosJob> claimNextPending() {
        return repository.findFirstByEstadoOrderByCreatedAsc(EstadoAsientoSueldosJob.PENDIENTE)
                .map(mapper::toDomain);
    }

    @Override
    public List<AsientoSueldosJob> findTop20ByPeriodo(Integer anho, Integer mes) {
        return repository.findTop20ByAnhoAndMesOrderByCreatedDesc(anho, mes).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public int marcarErrorProcesosVencidos(LocalDateTime heartbeatLimite, String mensaje) {
        List<AsientoSueldosJobEntity> vencidos = repository
                .findAllByEstadoAndHeartbeatBefore(EstadoAsientoSueldosJob.EN_PROCESO, heartbeatLimite);
        LocalDateTime ahora = LocalDateTime.now(ZoneOffset.UTC);
        vencidos.forEach(job -> {
            job.setEstado(EstadoAsientoSueldosJob.ERROR);
            job.setMensaje(recortar(mensaje, 500));
            job.setFinalizado(ahora);
            job.setHeartbeat(ahora);
        });
        repository.saveAll(vencidos);
        return vencidos.size();
    }

    @Override
    public int marcarErrorProcesosEnCurso(String mensaje) {
        List<AsientoSueldosJobEntity> enCurso = repository
                .findAllByEstado(EstadoAsientoSueldosJob.EN_PROCESO);
        LocalDateTime ahora = LocalDateTime.now(ZoneOffset.UTC);
        enCurso.forEach(job -> {
            job.setEstado(EstadoAsientoSueldosJob.ERROR);
            job.setMensaje(recortar(mensaje, 500));
            job.setFinalizado(ahora);
            job.setHeartbeat(ahora);
        });
        repository.saveAll(enCurso);
        return enCurso.size();
    }

    @Override
    public int deleteFinalizadosBefore(LocalDateTime limite) {
        List<AsientoSueldosJobEntity> viejos = repository
                .findAllByEstadoInAndFinalizadoBefore(FINALIZADOS, limite);
        repository.deleteAll(viejos);
        return viejos.size();
    }

    private static String recortar(String texto, int maximo) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= maximo ? texto : texto.substring(0, maximo);
    }
}
