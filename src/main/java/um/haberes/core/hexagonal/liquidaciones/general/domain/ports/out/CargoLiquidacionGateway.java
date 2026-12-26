package um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.CargoLiquidacionView;

public interface CargoLiquidacionGateway {
    List<CargoLiquidacionView> porLegajo(Long legajoId, Integer anho, Integer mes);
    List<CargoLiquidacionView> porPeriodo(Integer anho, Integer mes);
}
