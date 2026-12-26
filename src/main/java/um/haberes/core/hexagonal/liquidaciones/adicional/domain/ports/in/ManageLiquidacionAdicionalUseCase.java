package um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional;

public interface ManageLiquidacionAdicionalUseCase {
    void deleteAllByLegajo(Long legajoId, Integer anho, Integer mes);
    LiquidacionAdicional add(LiquidacionAdicional liquidacionAdicional);
}
