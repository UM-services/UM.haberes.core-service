package um.haberes.core.hexagonal.liquidaciones.individual.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.PersonaView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.PersonaGateway;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class PersonaIndividualGatewayAdapter implements PersonaGateway {

    private final GetPersonaByLegajoUseCase getPersonaByLegajoUseCase;

    @Override
    public Optional<PersonaView> porLegajo(Long legajoId) {
        return getPersonaByLegajoUseCase.getPersonaByLegajo(legajoId)
                .map(persona -> new PersonaView(persona.getLegajoId(), persona.getDocumento(),
                        persona.getApellido(), persona.getNombre(), persona.getEstado(),
                        persona.getLiquida(), persona.getDependenciaId(), persona.getSalida()));
    }
}
