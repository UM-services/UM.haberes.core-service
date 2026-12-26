package um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CargoLiquidacionView;

public interface CargoLiquidacionCategoriaGateway {
    List<CargoLiquidacionView> porLegajo(Long legajoId, Integer anho, Integer mes);
}
