package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.LiquidacionLoteGateway;

@Component
@RequiredArgsConstructor
public class LiquidacionLoteGatewayAdapter implements LiquidacionLoteGateway {

    private final GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;

    @Override
    public List<Long> legajosLiquidados(Integer anho, Integer mes) {
        return getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes, 0).stream()
                .map(l -> l.getLegajoId())
                .distinct()
                .toList();
    }
}
