package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionVersionEntity;

public interface JpaCargoLiquidacionVersionRepository extends JpaRepository<CargoLiquidacionVersionEntity, Long> {
    Optional<CargoLiquidacionVersionEntity> findTopByLegajoIdAndAnhoAndMesOrderByVersionDesc(
            Long legajoId, Integer anho, Integer mes);
}
