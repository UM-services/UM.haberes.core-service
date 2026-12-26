package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionPeriodoEntity;

public interface JpaCargoLiquidacionPeriodoRepository extends JpaRepository<CargoLiquidacionPeriodoEntity, Long> {
    List<CargoLiquidacionPeriodoEntity> findAllByLegajoIdAndCategoriaIdAndPeriodoGreaterThanEqual(
            Long legajoId, Integer categoriaId, Long periodo);
}
