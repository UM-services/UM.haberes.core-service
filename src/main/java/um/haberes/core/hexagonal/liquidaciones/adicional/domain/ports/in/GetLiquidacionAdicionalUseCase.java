package um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional;

public interface GetLiquidacionAdicionalUseCase {
    List<LiquidacionAdicional> findAllByLegajo(Long legajoId, Integer anho, Integer mes);
    List<LiquidacionAdicional> findAllByPeriodo(Integer anho, Integer mes);
    LiquidacionAdicional findByDependencia(Long legajoId, Integer anho, Integer mes, Integer dependenciaId);
    List<LiquidacionAdicional> findAllByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes);
}
