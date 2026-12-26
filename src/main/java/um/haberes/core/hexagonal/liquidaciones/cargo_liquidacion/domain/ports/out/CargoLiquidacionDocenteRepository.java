package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionDocente;

public interface CargoLiquidacionDocenteRepository {
    List<CargoLiquidacionDocente> findAllByAnhoAndMes(Integer anho, Integer mes);
}
