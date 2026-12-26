package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.repository;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.entity.AfipConceptoSueldoSearchEntity;

@RequiredArgsConstructor
public class JpaAfipConceptoSueldoSearchRepositoryCustomImpl implements JpaAfipConceptoSueldoSearchRepositoryCustom {
    private final EntityManager entityManager;

    @Override
    public List<AfipConceptoSueldoSearchEntity> findAllByAsignadoAndConditions(List<String> conditions) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<AfipConceptoSueldoSearchEntity> query = criteriaBuilder.createQuery(AfipConceptoSueldoSearchEntity.class);
        Root<AfipConceptoSueldoSearchEntity> root = query.from(AfipConceptoSueldoSearchEntity.class);
        List<Predicate> predicates = new ArrayList<>();
        conditions.forEach(condition -> predicates.add(criteriaBuilder.like(root.get("search"), "%" + condition + "%")));
        query.select(root).where(predicates.toArray(new Predicate[0]));
        query.orderBy(criteriaBuilder.asc(root.get("search")));
        return entityManager.createQuery(query).setMaxResults(50).getResultList();
    }
}
