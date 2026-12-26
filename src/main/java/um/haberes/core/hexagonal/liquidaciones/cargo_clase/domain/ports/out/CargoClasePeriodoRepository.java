package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClasePeriodo;

public interface CargoClasePeriodoRepository {
    List<CargoClasePeriodo> findAllByFacultadIdOrderByLegajoId(Integer facultadId);
    List<CargoClasePeriodo> findAllByLegajoIdOrderByCargoClasePeriodoIdDesc(Long legajoId);
    Optional<CargoClasePeriodo> findByCargoClasePeriodoId(Long cargoClasePeriodoId);
    List<CargoClasePeriodo> findAllByCargoClasePeriodoIds(List<Long> cargoClasePeriodoIds);
    CargoClasePeriodo save(CargoClasePeriodo cargoClasePeriodo);
    void deleteByCargoClasePeriodoId(Long cargoClasePeriodoId);
}
