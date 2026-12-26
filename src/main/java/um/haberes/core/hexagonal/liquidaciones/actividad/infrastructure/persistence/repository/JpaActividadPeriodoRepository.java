package um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.entity.ActividadPeriodoEntity;

@Repository
public interface JpaActividadPeriodoRepository extends JpaRepository<ActividadPeriodoEntity, Long> {
    List<ActividadPeriodoEntity> findAllByLegajoIdAndPeriodoGreaterThanEqual(Long legajoId, Long periodo, Sort sort);
}
