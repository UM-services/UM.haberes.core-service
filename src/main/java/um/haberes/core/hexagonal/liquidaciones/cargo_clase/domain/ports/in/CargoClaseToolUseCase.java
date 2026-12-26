package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClasePeriodo;

public interface CargoClaseToolUseCase {
    void updateValorHora(Integer anho, Integer mes);
    String deleteCargo(Long cargoClasePeriodoId);
    String addCargo(CargoClasePeriodo cargoClasePeriodo);
    String changeHasta(Long cargoClasePeriodoId, Integer anhoHasta, Integer mesHasta);
}
