package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.LiquidacionFiscalView;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.PersonaFiscalView;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out.LiquidacionAfipGateway;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;

@Component
@RequiredArgsConstructor
public class LiquidacionAfipGatewayAdapter implements LiquidacionAfipGateway {

    private final GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;

    @Override
    public List<LiquidacionFiscalView> porPeriodoFiscal(Integer anho, Integer mes) {
        return getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes).stream()
                .map(l -> {
                    var p = l.getPersona();
                    PersonaFiscalView persona = p == null ? null : new PersonaFiscalView(p.getLegajoId(),
                            p.getCuil(), p.getApellido(), p.getNombre(), p.getEstado(), p.getEstadoAfip(),
                            p.getSituacionAfip(), p.getActividadAfip(), p.getLocalidadAfip(),
                            p.getModeloContratacionAfip(), p.getObraSocial());
                    return new LiquidacionFiscalView(l.getLegajoId(), persona);
                })
                .toList();
    }
}
