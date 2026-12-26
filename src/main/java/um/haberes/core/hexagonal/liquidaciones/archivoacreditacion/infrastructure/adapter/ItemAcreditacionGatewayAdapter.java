package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ItemAcreditacionView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ItemAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByNetoPositivoUseCase;

@Component
@RequiredArgsConstructor
public class ItemAcreditacionGatewayAdapter implements ItemAcreditacionGateway {

    private final GetItemsByNetoPositivoUseCase getItemsByNetoPositivoUseCase;
    private final GetItemByUniqueKeyUseCase getItemByUniqueKeyUseCase;

    @Override
    public List<ItemAcreditacionView> netoPositivo(Integer anho, Integer mes) {
        return getItemsByNetoPositivoUseCase.getItemsByNetoPositivo(anho, mes).stream()
                .map(item -> new ItemAcreditacionView(item.getLegajoId(), item.getCodigoId(),
                        item.getImporte()))
                .toList();
    }

    @Override
    public Optional<BigDecimal> importePorUnique(Long legajoId, Integer anho, Integer mes, Integer codigoId) {
        return getItemByUniqueKeyUseCase.getItemByUniqueKey(legajoId, anho, mes, codigoId)
                .map(item -> item.getImporte());
    }
}
