package um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.repository;

import java.util.List;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaSearchEntity;

public interface JpaPersonaSearchRepositoryCustom {
    List<PersonaSearchEntity> findAllByStrings(List<String> conditions);
}
