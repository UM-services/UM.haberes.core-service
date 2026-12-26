package um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ItemDetalleReciboView;

public interface ItemDetalleReciboGateway {

    List<ItemDetalleReciboView> findAll(Long legajoId, Integer anho, Integer mes);

    List<ItemDetalleReciboView> generar(Long legajoId, Integer anho, Integer mes);
}
