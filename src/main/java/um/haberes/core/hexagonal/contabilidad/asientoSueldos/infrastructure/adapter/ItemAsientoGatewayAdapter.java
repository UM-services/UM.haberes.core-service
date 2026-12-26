package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.ItemAsientoGateway;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoAndCodigosUseCase;

@Component
@RequiredArgsConstructor
public class ItemAsientoGatewayAdapter implements ItemAsientoGateway {

    private final GetItemsByLegajoAndCodigosUseCase getItemsByLegajoAndCodigosUseCase;

    @Override
    public Optional<BigDecimal> importePorLegajoYCodigos(Long legajoId, Integer anho, Integer mes,
            List<Integer> codigos) {
        return getItemsByLegajoAndCodigosUseCase.getItemsByLegajoAndCodigos(legajoId, anho, mes, codigos).stream()
                .findFirst()
                .map(item -> item.getImporte());
    }
}
