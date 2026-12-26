package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.repository;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.entity.AfipConceptoSueldoSearchEntity;

public interface JpaAfipConceptoSueldoSearchRepositoryCustom {
    List<AfipConceptoSueldoSearchEntity> findAllByAsignadoAndConditions(List<String> conditions);
}
