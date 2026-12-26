package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.entity.AfipConceptoSueldoSearchEntity;

public interface JpaAfipConceptoSueldoSearchRepository extends JpaRepository<AfipConceptoSueldoSearchEntity, Long>,
        JpaAfipConceptoSueldoSearchRepositoryCustom {
}
