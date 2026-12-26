package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalleItemView;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ItemDetalleItemGateway;

@Component
@RequiredArgsConstructor
public class ItemDetalleItemGatewayAdapter implements ItemDetalleItemGateway {

    private final GetItemsByLegajoUseCase getItemsByLegajoUseCase;

    @Override
    public List<ItemDetalleItemView> porLegajo(Long legajoId, Integer anho, Integer mes) {
        return getItemsByLegajoUseCase.getItemsByLegajo(legajoId, anho, mes).stream()
                .map(item -> {
                    String nombre = item.getCodigoNombre();
                    if ((nombre == null || nombre.isBlank()) && item.getCodigo() != null) {
                        nombre = item.getCodigo().getNombre();
                    }
                    return new ItemDetalleItemView(item.getCodigoId(), nombre, item.getImporte());
                })
                .toList();
    }
}
