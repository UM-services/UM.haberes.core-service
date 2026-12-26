package um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.entity.DocenteDesignacionEntity;

@Repository
public interface JpaDocenteDesignacionRepository extends JpaRepository<DocenteDesignacionEntity, Long> {
    List<DocenteDesignacionEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    List<DocenteDesignacionEntity> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
}
