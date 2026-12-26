package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetallePeriodo;

public interface CargoClaseDetallePeriodoUseCase {
    List<CargoClaseDetallePeriodo> findAllLiquidadoByPeriodoResto(Integer anho, Integer mes);
}
