package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.adapter;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContextoAfipContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.LiquidacionContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.in.CalcularContextoAfipContribucionUseCase;
import um.haberes.core.hexagonal.liquidaciones.general.domain.ports.in.MakeAfipContextUseCase;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlByPeriodoUseCase;

@Service
@RequiredArgsConstructor
public class ContextoAfipContribucionLegacyAdapter implements CalcularContextoAfipContribucionUseCase {
    private final MakeAfipContextUseCase afipContextService;
    private final GetControlByPeriodoUseCase controlService;

    @Override
    public ContextoAfipContribucion calcular(Integer anho, Integer mes, LiquidacionContribucion datos) {
        um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control control = controlService.findByPeriodoOpcional(anho, mes).orElse(null);
        if (control == null) {
            return null;
        }
        um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.PersonaLiquidacion persona = null;
        if (datos.personaId() != null) {
            persona = um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.PersonaLiquidacion.builder()
                    .legajoId(datos.personaId())
                    .cuil(datos.cuil())
                    .apellido(datos.apellido())
                    .nombre(datos.nombre())
                    .estado(datos.estado() == null ? 0 : datos.estado())
                    .estadoAfip(datos.estadoAfip() == null ? 0 : datos.estadoAfip())
                    .situacionAfip(datos.situacionAfip() == null ? 0 : datos.situacionAfip())
                    .actividadAfip(datos.actividadAfip())
                    .localidadAfip(datos.localidadAfip())
                    .modeloContratacionAfip(datos.modeloContratacionAfip())
                    .obraSocial(datos.obraSocial())
                    .build();
        }
        um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion = um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion.builder()
                .legajoId(datos.legajoId())
                .anho(datos.anho())
                .mes(datos.mes())
                .persona(persona)
                .build();
        var contexto = afipContextService.makeByLegajo(liquidacion, control);
        return new ContextoAfipContribucion(contexto.getCuil(), contexto.getBaseImponible1(),
                contexto.getBaseImponible4(), contexto.getBaseImponible5(),
                contexto.getBaseImponible8(), contexto.getBaseImponible9(),
                contexto.getBaseImponible10());
    }
}
