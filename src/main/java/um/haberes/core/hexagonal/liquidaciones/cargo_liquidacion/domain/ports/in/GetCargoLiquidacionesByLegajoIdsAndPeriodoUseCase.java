package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;

public interface GetCargoLiquidacionesByLegajoIdsAndPeriodoUseCase {
    List<CargoLiquidacion> getCargoLiquidacionesByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes);
}
