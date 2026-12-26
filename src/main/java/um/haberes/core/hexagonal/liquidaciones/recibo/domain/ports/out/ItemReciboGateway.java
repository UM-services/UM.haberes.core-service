package um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ItemReciboView;

public interface ItemReciboGateway {

    List<ItemReciboView> porLegajo(Long legajoId, Integer anho, Integer mes);
}
