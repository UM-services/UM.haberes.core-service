package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.EliminarItemsEnCeroGateway;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.DeleteZeroItemsByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class EliminarItemsEnCeroGatewayAdapter implements EliminarItemsEnCeroGateway {

    private final DeleteZeroItemsByLegajoUseCase deleteZeroItemsByLegajoUseCase;

    @Override
    public void eliminarItemsEnCero(Long legajoId, Integer anho, Integer mes) {
        deleteZeroItemsByLegajoUseCase.deleteZeroItemsByLegajo(legajoId, anho, mes);
    }
}
