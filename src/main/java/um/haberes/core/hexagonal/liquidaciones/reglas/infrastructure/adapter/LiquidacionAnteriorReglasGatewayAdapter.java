package um.haberes.core.hexagonal.liquidaciones.reglas.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByPeriodoAnteriorUseCase;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.model.LiquidacionReglasView;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.LiquidacionAnteriorReglasGateway;

@Component
@RequiredArgsConstructor
public class LiquidacionAnteriorReglasGatewayAdapter implements LiquidacionAnteriorReglasGateway {

    private final GetLiquidacionByPeriodoAnteriorUseCase getLiquidacionByPeriodoAnteriorUseCase;

    @Override
    public Optional<LiquidacionReglasView> porPeriodoAnterior(Long legajoId, Integer anho, Integer mes) {
        return getLiquidacionByPeriodoAnteriorUseCase.getLiquidacionByPeriodoAnterior(legajoId, anho, mes)
                .map(liquidacion -> new LiquidacionReglasView(liquidacion.getEstado(), liquidacion.getLiquida()));
    }
}
