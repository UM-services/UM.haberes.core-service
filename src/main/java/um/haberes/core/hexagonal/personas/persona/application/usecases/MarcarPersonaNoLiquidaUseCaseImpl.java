package um.haberes.core.hexagonal.personas.persona.application.usecases;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.application.exception.PersonaException;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.MarcarPersonaNoLiquidaUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.UpdatePersonaUseCase;

@Component
@RequiredArgsConstructor
public class MarcarPersonaNoLiquidaUseCaseImpl implements MarcarPersonaNoLiquidaUseCase {

    private static final String NO_LIQUIDA = "N";

    private final GetPersonaByLegajoUseCase getPersonaByLegajoUseCase;
    private final UpdatePersonaUseCase updatePersonaUseCase;

    @Override
    public void marcarNoLiquida(Long legajoId) {
        Persona persona = getPersonaByLegajoUseCase.getPersonaByLegajo(legajoId)
                .orElseThrow(() -> new PersonaException(legajoId));
        if (!NO_LIQUIDA.equals(persona.getLiquida())) {
            persona.setLiquida(NO_LIQUIDA);
            if (updatePersonaUseCase.updatePersona(legajoId, persona).isEmpty()) {
                throw new PersonaException(legajoId);
            }
        }
    }
}
