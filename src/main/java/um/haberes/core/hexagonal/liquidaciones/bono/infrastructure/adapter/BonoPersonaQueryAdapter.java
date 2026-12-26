package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.PersonaQueryPort;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class BonoPersonaQueryAdapter implements PersonaQueryPort {
    private final GetPersonaByLegajoUseCase personaUseCase;

    @Override
    public Optional<Integer> findDependenciaIdByLegajoId(Long legajoId) {
        return personaUseCase.getPersonaByLegajo(legajoId).map(persona -> persona.getDependenciaId());
    }
}
