package um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;

public interface ItemDetalleRepository {

    List<ItemDetalle> findAllByLegajo(Long legajoId, Integer anho, Integer mes);

    List<ItemDetalle> replace(Long legajoId, Integer anho, Integer mes, List<ItemDetalle> filas);

    void deleteByLegajo(Long legajoId, Integer anho, Integer mes);
}
