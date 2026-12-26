package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.adapter;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadDuplicada;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.NovedadDuplicadaRepository;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity.NovedadEntity;

@Component
@RequiredArgsConstructor
public class NovedadDuplicadaRepositoryAdapter implements NovedadDuplicadaRepository {

    private final EntityManager entityManager;

    @Override
    public List<NovedadDuplicada> findAllByPeriodo(Integer anho, Integer mes) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Object[]> query = criteriaBuilder.createQuery(Object[].class);
        Root<NovedadEntity> root = query.from(NovedadEntity.class);

        query.multiselect(
                root.get("legajoId"),
                root.get("anho"),
                root.get("mes"),
                root.get("codigoId"),
                criteriaBuilder.count(root));
        query.where(
                criteriaBuilder.equal(root.get("anho"), anho),
                criteriaBuilder.equal(root.get("mes"), mes),
                criteriaBuilder.isNull(root.get("dependenciaId")),
                criteriaBuilder.isNotNull(root.get("codigoId")));
        query.groupBy(
                root.get("legajoId"),
                root.get("anho"),
                root.get("mes"),
                root.get("codigoId"));
        query.having(criteriaBuilder.gt(criteriaBuilder.count(root), 1L));

        List<NovedadDuplicada> duplicadas = new ArrayList<>();
        for (Object[] fila : entityManager.createQuery(query).getResultList()) {
            Long legajoId = (Long) fila[0];
            Integer anhoFila = (Integer) fila[1];
            Integer mesFila = (Integer) fila[2];
            Integer codigoId = (Integer) fila[3];
            Number cantidad = (Number) fila[4];
            duplicadas.add(new NovedadDuplicada(
                    legajoId + "." + anhoFila + "." + mesFila + "." + codigoId,
                    legajoId, anhoFila, mesFila, codigoId, cantidad.intValue()));
        }
        return duplicadas;
    }
}
