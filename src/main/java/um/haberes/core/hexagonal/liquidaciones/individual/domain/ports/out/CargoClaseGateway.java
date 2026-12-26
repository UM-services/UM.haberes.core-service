package um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.CargoConClaseView;

public interface CargoClaseGateway {

    List<CargoConClaseView> porLegajo(Long legajoId, Integer anho, Integer mes);

    boolean tieneCargos(Long legajoId, Integer anho, Integer mes);
}
