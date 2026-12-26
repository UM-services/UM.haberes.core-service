package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ItemReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ItemReciboGateway;

@Component
@RequiredArgsConstructor
public class ItemReciboGatewayAdapter implements ItemReciboGateway {

    private final GetItemsByLegajoUseCase getItemsByLegajoUseCase;

    @Override
    public List<ItemReciboView> porLegajo(Long legajoId, Integer anho, Integer mes) {
        return getItemsByLegajoUseCase.getItemsByLegajo(legajoId, anho, mes).stream()
                .map(item -> new ItemReciboView(item.getCodigoId(), item.getCodigoNombre(),
                        item.getImporte()))
                .toList();
    }
}
