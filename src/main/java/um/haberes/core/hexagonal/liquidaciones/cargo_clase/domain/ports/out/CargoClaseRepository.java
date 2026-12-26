package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase;

public interface CargoClaseRepository {
    List<CargoClase> findAll();
    Optional<CargoClase> findByCargoClaseId(Long cargoClaseId);
    List<CargoClase> findAllByCargoClaseIds(List<Long> cargoClaseIds);
    CargoClase save(CargoClase cargoClase);
}
