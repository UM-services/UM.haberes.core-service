package um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.CargoLiquidacionView;

public interface CargoLiquidacionGateway {
    List<CargoLiquidacionView> porLegajo(Long legajoId, Integer anho, Integer mes);
}
