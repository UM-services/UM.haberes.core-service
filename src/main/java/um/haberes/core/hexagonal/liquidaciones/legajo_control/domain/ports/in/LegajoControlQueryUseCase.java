package um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl;

public interface LegajoControlQueryUseCase {
    List<LegajoControl> findAllByPeriodo(Integer anho, Integer mes);
    List<LegajoControl> findAllLiquidadoByPeriodo(Integer anho, Integer mes);
    List<LegajoControl> findAllDependenciaByPeriodo(Integer anho, Integer mes, Integer dependenciaId, String filtro);
    LegajoControl findByUnique(Long legajoId, Integer anho, Integer mes);
    Optional<LegajoControl> findOptionalByUnique(Long legajoId, Integer anho, Integer mes);
    List<LegajoControl> findByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes);
}
