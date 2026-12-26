package um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.in;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;

public interface ItemDetalleUseCase {

    List<ItemDetalle> findAll(Long legajoId, Integer anho, Integer mes);

    List<ItemDetalle> generar(Long legajoId, Integer anho, Integer mes);
}
