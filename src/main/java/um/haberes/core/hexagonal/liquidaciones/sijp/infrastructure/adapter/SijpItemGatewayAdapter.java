package um.haberes.core.hexagonal.liquidaciones.sijp.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ItemLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.ItemGateway;

@Component
@RequiredArgsConstructor
public class SijpItemGatewayAdapter implements ItemGateway {

    private final GetItemsByPeriodoUseCase getItemsByPeriodoUseCase;

    @Override
    public List<ItemLiquidacionView> porPeriodo(Integer anho, Integer mes) {
        return getItemsByPeriodoUseCase.getItemsByPeriodo(anho, mes).stream()
                .map(item -> new ItemLiquidacionView(item.getLegajoId(), item.getAnho(), item.getMes(),
                        item.getCodigoId(), item.getCodigoNombre(), item.getImporte()))
                .toList();
    }
}
