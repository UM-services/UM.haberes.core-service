package um.haberes.core.hexagonal.personas.persona.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByAnhoAndMesBetweenUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.LiquidacionPersonaLegajosGateway;

@Component
@RequiredArgsConstructor
public class LiquidacionPersonaLegajosGatewayAdapter implements LiquidacionPersonaLegajosGateway {

    private final GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;
    private final GetLiquidacionesByAnhoAndMesBetweenUseCase getLiquidacionesByAnhoAndMesBetweenUseCase;

    @Override
    public List<Long> legajosLiquidados(Integer anho, Integer mes) {
        return getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes, 0).stream()
                .map(l -> l.getLegajoId())
                .distinct()
                .toList();
    }

    @Override
    public List<Long> legajosLiquidadosEntre(Integer anho, Integer mesDesde, Integer mesHasta) {
        return getLiquidacionesByAnhoAndMesBetweenUseCase
                .getLiquidacionesByAnhoAndMesBetween(anho, mesDesde, mesHasta).stream()
                .map(l -> l.getLegajoId())
                .toList();
    }
}
