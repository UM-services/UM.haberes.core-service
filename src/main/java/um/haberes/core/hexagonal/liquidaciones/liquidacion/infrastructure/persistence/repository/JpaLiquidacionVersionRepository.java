package um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.persistence.entity.LiquidacionVersionEntity;

public interface JpaLiquidacionVersionRepository extends JpaRepository<LiquidacionVersionEntity, Long> {
}
