package um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.entity.ActividadEntity;

@Repository
public interface JpaActividadRepository extends JpaRepository<ActividadEntity, Long> {
    List<ActividadEntity> findAllByLegajoId(Long legajoId, Sort sort);
    Optional<ActividadEntity> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<ActividadEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
}
