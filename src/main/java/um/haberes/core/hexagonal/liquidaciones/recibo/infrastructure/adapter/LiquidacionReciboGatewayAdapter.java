package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.LiquidacionReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.LiquidacionReciboGateway;

@Component
@RequiredArgsConstructor
public class LiquidacionReciboGatewayAdapter implements LiquidacionReciboGateway {

    private final GetLiquidacionesByPeriodoLegajoUseCase getLiquidacionesByPeriodoLegajoUseCase;

    @Override
    public Optional<LiquidacionReciboView> porPeriodoLegajo(Integer anho, Integer mes, Long legajoId,
            Integer limit) {
        return getLiquidacionesByPeriodoLegajoUseCase
                .getLiquidacionesByPeriodoLegajo(anho, mes, legajoId, limit).stream()
                .findFirst()
                .map(liquidacion -> {
                    var persona = liquidacion.getPersona();
                    if (persona == null) {
                        return new LiquidacionReciboView(false, "", "", null, null, null);
                    }
                    return new LiquidacionReciboView(true, persona.getApellidoNombre(), persona.getCuil(),
                            persona.getDocumento(), persona.getAltaAdministrativa(),
                            persona.getAltaDocente());
                });
    }
}
