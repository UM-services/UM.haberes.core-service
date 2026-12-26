package um.haberes.core.hexagonal.liquidaciones.legajo_banco.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByNetoPositivoUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.out.LegajoBancoConsultaGateway;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByLegajoIdsAndPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesByCodigoUseCase;

@Component
@RequiredArgsConstructor
public class LegajoBancoConsultaGatewayAdapter implements LegajoBancoConsultaGateway {
    private final GetItemsByNetoPositivoUseCase itemsUseCase;
    private final GetLiquidacionesByLegajoIdsAndPeriodoUseCase liquidacionesUseCase;
    private final GetNovedadesByCodigoUseCase novedadesUseCase;

    @Override
    public List<Long> legajoIdsConLiquidacionPorItemsNetoPositivo(Integer anho, Integer mes) {
        List<Long> legajoIds = itemsUseCase.getItemsByNetoPositivo(anho, mes).stream()
                .map(item -> item.getLegajoId()).toList();
        return liquidacionesUseCase.getLiquidacionesByLegajoIdsAndPeriodo(legajoIds, anho, mes).stream()
                .map(liquidacion -> liquidacion.getLegajoId()).toList();
    }

    @Override
    public List<Long> legajoIdsConNovedadPorCodigo(Integer codigoId, Integer anho, Integer mes) {
        return novedadesUseCase.getNovedadesByCodigo(codigoId, anho, mes).stream()
                .map(novedad -> novedad.getLegajoId()).toList();
    }
}
