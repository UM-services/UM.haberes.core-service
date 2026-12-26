package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoConClaseView;

public interface GetCargosConClaseUseCase {

    List<CargoConClaseView> porLegajo(Long legajoId, Integer anho, Integer mes);

    boolean tieneCargos(Long legajoId, Integer anho, Integer mes);
}
