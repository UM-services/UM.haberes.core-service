package um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaSearchEntity;

public interface JpaPersonaSearchRepository extends JpaRepository<PersonaSearchEntity, Long>,
        JpaPersonaSearchRepositoryCustom {
}
