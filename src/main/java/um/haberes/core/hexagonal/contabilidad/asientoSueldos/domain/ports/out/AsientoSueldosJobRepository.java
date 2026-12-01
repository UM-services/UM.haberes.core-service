package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosJob;

/** Persistencia del job de generación individual. */
public interface AsientoSueldosJobRepository {

    AsientoSueldosJob save(AsientoSueldosJob job);

    Optional<AsientoSueldosJob> findById(String jobId);

    Optional<AsientoSueldosJob> findActivo(Integer anho, Integer mes);

    boolean existsActivo(Integer anho, Integer mes);

    Optional<AsientoSueldosJob> claimNextPending();

    List<AsientoSueldosJob> findTop20ByPeriodo(Integer anho, Integer mes);

    int marcarErrorProcesosVencidos(LocalDateTime heartbeatLimite, String mensaje);

    int marcarErrorProcesosEnCurso(String mensaje);

    int deleteFinalizadosBefore(LocalDateTime limite);
}
