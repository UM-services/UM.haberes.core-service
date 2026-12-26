package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.LiquidacionContribucionDatos;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.LiquidacionContribucionGateway;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoAndLegajoIdsUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;

@Component
@RequiredArgsConstructor
public class LiquidacionContribucionGatewayAdapter implements LiquidacionContribucionGateway {

    private final GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;
    private final GetLiquidacionesByPeriodoAndLegajoIdsUseCase getLiquidacionesByPeriodoAndLegajoIdsUseCase;

    @Override
    public List<LiquidacionContribucionDatos> porPeriodo(Integer anho, Integer mes) {
        return getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes, 0).stream()
                .map(liquidacion -> {
                    var persona = liquidacion.getPersona();
                    if (persona == null) {
                        return new LiquidacionContribucionDatos(liquidacion.getLegajoId(),
                                liquidacion.getAnho(), liquidacion.getMes(), false, null, null, null,
                                null, null, null, null, null, null, null, null, null);
                    }
                    return new LiquidacionContribucionDatos(liquidacion.getLegajoId(),
                            liquidacion.getAnho(), liquidacion.getMes(), true, persona.getLegajoId(),
                            persona.getCuil(), persona.getApellido(), persona.getNombre(),
                            persona.getApellidoNombre(), persona.getEstado(), persona.getEstadoAfip(),
                            persona.getSituacionAfip(), persona.getActividadAfip(),
                            persona.getLocalidadAfip(), persona.getModeloContratacionAfip(),
                            persona.getObraSocial());
                })
                .toList();
    }

    @Override
    public List<LiquidacionContribucionDatos> porPeriodoYLegajos(Integer anho, Integer mes,
            List<Long> legajoIds) {
        return getLiquidacionesByPeriodoAndLegajoIdsUseCase
                .getLiquidacionesByPeriodoAndLegajoIds(anho, mes, legajoIds).stream()
                .map(liquidacion -> {
                    var persona = liquidacion.getPersona();
                    if (persona == null) {
                        return new LiquidacionContribucionDatos(liquidacion.getLegajoId(),
                                liquidacion.getAnho(), liquidacion.getMes(), false, null, null, null,
                                null, null, null, null, null, null, null, null, null);
                    }
                    return new LiquidacionContribucionDatos(liquidacion.getLegajoId(),
                            liquidacion.getAnho(), liquidacion.getMes(), true, persona.getLegajoId(),
                            persona.getCuil(), persona.getApellido(), persona.getNombre(),
                            persona.getApellidoNombre(), persona.getEstado(), persona.getEstadoAfip(),
                            persona.getSituacionAfip(), persona.getActividadAfip(),
                            persona.getLocalidadAfip(), persona.getModeloContratacionAfip(),
                            persona.getObraSocial());
                })
                .toList();
    }
}
