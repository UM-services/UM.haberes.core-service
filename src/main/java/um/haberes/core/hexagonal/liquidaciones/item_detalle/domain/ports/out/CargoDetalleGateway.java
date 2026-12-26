package um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.CargoDetalleBasicoView;

public interface CargoDetalleGateway {

    List<CargoDetalleBasicoView> porLegajo(Long legajoId, Integer anho, Integer mes);
}
