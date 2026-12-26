package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase;

public interface CargoClaseUseCase {
    List<CargoClase> findAll();
    CargoClase findByCargoClaseId(Long cargoClaseId);
    CargoClase add(CargoClase cargoClase);
    CargoClase update(CargoClase cargoClase, Long cargoClaseId);
}
