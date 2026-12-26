package um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.persistence.entity.LiquidacionPeriodoEntity;

public interface JpaLiquidacionPeriodoRepository extends JpaRepository<LiquidacionPeriodoEntity, Long> {
    List<LiquidacionPeriodoEntity> findAllByLegajoIdAndPeriodoGreaterThanEqual(Long legajoId, Long periodo, Sort sort);
}
