package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.LiquidacionAcreditadaView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.LiquidacionAcreditadaGateway;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByAcreditadoUseCase;

@Component
@RequiredArgsConstructor
public class LiquidacionAcreditadaGatewayAdapter implements LiquidacionAcreditadaGateway {

    private final GetLiquidacionesByAcreditadoUseCase getLiquidacionesByAcreditadoUseCase;

    @Override
    public List<LiquidacionAcreditadaView> porAcreditado(Integer anho, Integer mes) {
        return getLiquidacionesByAcreditadoUseCase.getLiquidacionesByAcreditado(anho, mes).stream()
                .map(liquidacion -> new LiquidacionAcreditadaView(liquidacion.getLegajoId(),
                        liquidacion.getAnho(), liquidacion.getMes()))
                .toList();
    }
}
