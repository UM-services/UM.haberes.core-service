package um.haberes.core.hexagonal.personas.persona.domain.ports.in;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.personas.persona.domain.model.PersonaSnapshot;

public interface GetPersonaSnapshotByLegajoUseCase {
    Optional<PersonaSnapshot> findByLegajoId(Long legajoId);
    List<PersonaSnapshot> findByLegajoIds(List<Long> legajoIds);
}
