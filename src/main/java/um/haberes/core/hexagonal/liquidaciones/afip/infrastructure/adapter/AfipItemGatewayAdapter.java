package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ItemLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.PersonaFiscalItemView;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out.ItemGateway;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByCodigoUseCase;

@Component
@RequiredArgsConstructor
public class AfipItemGatewayAdapter implements ItemGateway {

    private final GetItemsByCodigoUseCase getItemsByCodigoUseCase;

    @Override
    public List<ItemLiquidacionView> porCodigos(List<Integer> codigoIds, Integer anho, Integer mes) {
        if (codigoIds == null || codigoIds.isEmpty()) {
            return List.of();
        }
        return codigoIds.stream()
                .flatMap(codigoId -> getItemsByCodigoUseCase.getItemsByCodigo(codigoId, anho, mes).stream()
                        .map(item -> {
                            var p = item.getPersona();
                            PersonaFiscalItemView persona = p == null ? null : new PersonaFiscalItemView(
                                    p.getLegajoId(), p.getCuil(), p.getApellido(), p.getNombre(),
                                    p.getEstado(), p.getEstadoAfip(), p.getSituacionAfip(),
                                    p.getActividadAfip(), p.getLocalidadAfip(),
                                    p.getModeloContratacionAfip(), p.getObraSocial());
                            return new ItemLiquidacionView(item.getLegajoId(), item.getAnho(), item.getMes(),
                                    item.getCodigoId(), item.getCodigoNombre(), item.getImporte(), persona);
                        }))
                .toList();
    }
}
