package um.haberes.core.hexagonal.seguridad.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;
import um.haberes.core.hexagonal.seguridad.domain.model.PersonaAuthView;
import um.haberes.core.hexagonal.seguridad.domain.ports.out.PersonaAuthGateway;

@Component
@RequiredArgsConstructor
public class PersonaAuthGatewayAdapter implements PersonaAuthGateway {

    private final GetPersonaByLegajoUseCase getPersonaByLegajoUseCase;

    @Override
    public Optional<PersonaAuthView> porLegajo(Long legajoId) {
        return getPersonaByLegajoUseCase.getPersonaByLegajo(legajoId)
                .map(persona -> new PersonaAuthView(persona.getLegajoId(), persona.getApellido(),
                        persona.getNombre()));
    }
}
