package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.entity.AfipConceptoSueldoEntity;

public interface JpaAfipConceptoSueldoRepository extends JpaRepository<AfipConceptoSueldoEntity, Long> {
    Optional<AfipConceptoSueldoEntity> findByAfipConceptoSueldoId(Long afipConceptoSueldoId);
}
