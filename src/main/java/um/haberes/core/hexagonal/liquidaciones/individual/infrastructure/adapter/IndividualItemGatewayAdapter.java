package um.haberes.core.hexagonal.liquidaciones.individual.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.ItemView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.ItemGateway;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class IndividualItemGatewayAdapter implements ItemGateway {

    private final GetItemsByLegajoUseCase getItemsByLegajoUseCase;

    @Override
    public List<ItemView> porLegajo(Long legajoId, Integer anho, Integer mes) {
        return getItemsByLegajoUseCase.getItemsByLegajo(legajoId, anho, mes).stream()
                .map(item -> {
                    String nombre = item.getCodigoNombre();
                    if ((nombre == null || nombre.isBlank()) && item.getCodigo() != null) {
                        nombre = item.getCodigo().getNombre();
                    }
                    return new ItemView(item.getItemId(), item.getCodigoId(), nombre, item.getImporte());
                })
                .toList();
    }
}
