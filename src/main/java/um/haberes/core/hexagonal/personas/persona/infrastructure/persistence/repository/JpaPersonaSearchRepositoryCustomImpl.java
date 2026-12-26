package um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.repository;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaSearchEntity;

@RequiredArgsConstructor
public class JpaPersonaSearchRepositoryCustomImpl implements JpaPersonaSearchRepositoryCustom {
    private final EntityManager entityManager;

    @Override
    public List<PersonaSearchEntity> findAllByStrings(List<String> conditions) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<PersonaSearchEntity> query = criteriaBuilder.createQuery(PersonaSearchEntity.class);
        Root<PersonaSearchEntity> root = query.from(PersonaSearchEntity.class);
        List<Predicate> predicates = new ArrayList<>();
        conditions.forEach(condition -> predicates.add(
                criteriaBuilder.like(root.get("search"), "%" + condition + "%")));
        query.select(root).where(predicates.toArray(new Predicate[0]));
        query.orderBy(criteriaBuilder.asc(root.get("apellido")), criteriaBuilder.asc(root.get("nombre")));
        return entityManager.createQuery(query).setMaxResults(50).getResultList();
    }
}
