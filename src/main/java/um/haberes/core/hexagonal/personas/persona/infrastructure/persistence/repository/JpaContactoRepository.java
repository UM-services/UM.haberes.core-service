package um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.ContactoEntity;

public interface JpaContactoRepository extends JpaRepository<ContactoEntity, Long> {
    List<ContactoEntity> findAllByLegajoIdIn(List<Long> legajoIds);
    Optional<ContactoEntity> findByLegajoId(Long legajoId);
    void deleteByLegajoId(Long legajoId);
}
