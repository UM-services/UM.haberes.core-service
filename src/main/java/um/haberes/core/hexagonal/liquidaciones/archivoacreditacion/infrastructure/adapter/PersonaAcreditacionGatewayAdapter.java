package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.PersonaAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.PersonaAcreditacionGateway;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasByLegajoIdsUseCase;

@Component
@RequiredArgsConstructor
public class PersonaAcreditacionGatewayAdapter implements PersonaAcreditacionGateway {

    private final GetPersonasByLegajoIdsUseCase getPersonasByLegajoIdsUseCase;

    @Override
    public List<PersonaAcreditacion> porLegajos(List<Long> legajoIds) {
        return getPersonasByLegajoIdsUseCase.getPersonasByLegajoIds(legajoIds).stream()
                .map(persona -> new PersonaAcreditacion(persona.getLegajoId(), persona.getDocumento(),
                        persona.getApellido(), persona.getNombre(), persona.getCuil(),
                        persona.getDependenciaId(), persona.getSalida()))
                .toList();
    }
}
