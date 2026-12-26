package um.haberes.core.hexagonal.personas.persona.application.usecases;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.model.PersonaSnapshot;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaSnapshotByLegajoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.PersonaRepository;

@Component
@RequiredArgsConstructor
public class GetPersonaSnapshotByLegajoUseCaseImpl implements GetPersonaSnapshotByLegajoUseCase {
    private final PersonaRepository personaRepository;

    @Override
    public Optional<PersonaSnapshot> findByLegajoId(Long legajoId) {
        return personaRepository.findSnapshotByLegajoId(legajoId);
    }

    @Override
    public List<PersonaSnapshot> findByLegajoIds(List<Long> legajoIds) {
        return personaRepository.findSnapshotsByLegajoIds(legajoIds);
    }
}
