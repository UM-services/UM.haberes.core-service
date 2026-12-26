package um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl;

public interface LegajoControlRepository {
    List<LegajoControl> findAllByPeriodo(Integer anho, Integer mes);
    List<LegajoControl> findAllLiquidadoByPeriodo(Integer anho, Integer mes);
    Optional<LegajoControl> findByLegajoControlId(Long legajoControlId);
    Optional<LegajoControl> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<LegajoControl> findAllByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes);
    LegajoControl save(LegajoControl legajoControl);
    List<LegajoControl> saveAll(List<LegajoControl> legajos);
}
