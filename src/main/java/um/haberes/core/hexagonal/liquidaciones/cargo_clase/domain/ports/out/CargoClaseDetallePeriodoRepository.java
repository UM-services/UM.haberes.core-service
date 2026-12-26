package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetallePeriodo;

public interface CargoClaseDetallePeriodoRepository {
    List<CargoClaseDetallePeriodo> findAllByLiquidadoAndPeriodoGreaterThanEqual(Byte liquidado, Long periodo);
}
