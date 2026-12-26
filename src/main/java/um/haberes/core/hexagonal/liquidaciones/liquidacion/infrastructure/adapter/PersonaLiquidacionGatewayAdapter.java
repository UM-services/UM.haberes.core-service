package um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.adapter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.PersonaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.out.PersonaLiquidacionGateway;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasByLegajoIdsUseCase;

@Component
@RequiredArgsConstructor
public class PersonaLiquidacionGatewayAdapter implements PersonaLiquidacionGateway {

    private final GetPersonasByLegajoIdsUseCase getPersonasByLegajoIdsUseCase;

    @Override
    public Map<Long, PersonaLiquidacion> porLegajos(Set<Long> legajoIds) {
        Map<Long, PersonaLiquidacion> resultado = new LinkedHashMap<>();
        if (legajoIds == null || legajoIds.isEmpty()) {
            return resultado;
        }
        for (var persona : getPersonasByLegajoIdsUseCase.getPersonasByLegajoIds(legajoIds.stream().sorted().toList())) {
            resultado.put(persona.getLegajoId(), PersonaLiquidacion.builder()
                    .legajoId(persona.getLegajoId())
                    .documento(persona.getDocumento())
                    .apellido(persona.getApellido())
                    .nombre(persona.getNombre())
                    .nacimiento(persona.getNacimiento())
                    .altaDocente(persona.getAltaDocente())
                    .ajusteDocente(persona.getAjusteDocente())
                    .altaAdministrativa(persona.getAltaAdministrativa())
                    .ajusteAdministrativo(persona.getAjusteAdministrativo())
                    .estadoCivil(persona.getEstadoCivil())
                    .situacionId(persona.getSituacionId())
                    .reemplazoDesarraigo(persona.getReemplazoDesarraigo())
                    .mitadDesarraigo(persona.getMitadDesarraigo())
                    .cuil(persona.getCuil())
                    .posgrado(persona.getPosgrado())
                    .estado(persona.getEstado())
                    .liquida(persona.getLiquida())
                    .estadoAfip(persona.getEstadoAfip())
                    .dependenciaId(persona.getDependenciaId())
                    .salida(persona.getSalida())
                    .obraSocial(persona.getObraSocial())
                    .actividadAfip(persona.getActividadAfip())
                    .localidadAfip(persona.getLocalidadAfip())
                    .situacionAfip(persona.getSituacionAfip())
                    .modeloContratacionAfip(persona.getModeloContratacionAfip())
                    .build());
        }
        return resultado;
    }
}
