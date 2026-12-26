package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.entity.CodigoPeriodoEntity;

public interface JpaCodigoPeriodoRepository extends JpaRepository<CodigoPeriodoEntity, String> {
    List<CodigoPeriodoEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
}
