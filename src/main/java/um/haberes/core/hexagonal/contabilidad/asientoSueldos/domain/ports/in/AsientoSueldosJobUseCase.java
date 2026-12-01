package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in;

import java.util.List;
import java.util.Optional;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.InicioAsientoSueldosJob;

/** Ciclo de vida del job de generación de imputaciones individuales del período. */
public interface AsientoSueldosJobUseCase {

    InicioAsientoSueldosJob crear(Integer anho, Integer mes, Long usuarioId, String usuarioLogin);

    Optional<AsientoSueldosJob> findById(String jobId);

    List<AsientoSueldosJob> findAllByPeriodo(Integer anho, Integer mes);

    AsientoSueldosJob reintentar(String jobId);

    void cancelar(String jobId);
}
