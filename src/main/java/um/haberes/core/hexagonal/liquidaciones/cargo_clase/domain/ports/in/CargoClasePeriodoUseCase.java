package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClasePeriodo;

public interface CargoClasePeriodoUseCase {
    List<CargoClasePeriodo> findAllByFacultad(Integer facultadId);
    List<CargoClasePeriodo> findAllByLegajo(Long legajoId);
    CargoClasePeriodo findByCargoClasePeriodoId(Long cargoClasePeriodoId);
    CargoClasePeriodo add(CargoClasePeriodo cargoClasePeriodo);
    CargoClasePeriodo update(CargoClasePeriodo cargoClasePeriodo, Long cargoClasePeriodoId);
    void delete(Long cargoClasePeriodoId);
}
