package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.LiquidacionGeneracionGuardGateway;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByAcreditadoUseCase;

@Component
@RequiredArgsConstructor
public class LiquidacionGeneracionGuardGatewayAdapter implements LiquidacionGeneracionGuardGateway {
    private final GetLiquidacionByUniqueKeyUseCase byUniqueKeyUseCase;
    private final GetLiquidacionesByAcreditadoUseCase byAcreditadoUseCase;

    @Override
    public boolean legajoAcreditado(Long legajoId, Integer anho, Integer mes) {
        return byUniqueKeyUseCase.getLiquidacionByUniqueKey(legajoId, anho, mes)
                .map(liquidacion -> liquidacion.getFechaAcreditacion() != null).orElse(false);
    }
    @Override
    public boolean hayAcreditadasEnPeriodo(Integer anho, Integer mes) {
        return !byAcreditadoUseCase.getLiquidacionesByAcreditado(anho, mes).isEmpty();
    }
}
