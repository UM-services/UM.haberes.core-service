package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.CargoClaseDetallePeriodoEntity;

public interface JpaCargoClaseDetallePeriodoRepository extends JpaRepository<CargoClaseDetallePeriodoEntity, Long> {
    List<CargoClaseDetallePeriodoEntity> findAllByLiquidadoAndPeriodoGreaterThanEqual(Byte liquidado, Long periodo);
}
