package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.CargoClasePeriodoEntity;

public interface JpaCargoClasePeriodoRepository extends JpaRepository<CargoClasePeriodoEntity, Long> {
    List<CargoClasePeriodoEntity> findAllByFacultadIdOrderByLegajoId(Integer facultadId);
    List<CargoClasePeriodoEntity> findAllByLegajoIdOrderByCargoClasePeriodoIdDesc(Long legajoId);
    Optional<CargoClasePeriodoEntity> findByCargoClasePeriodoId(Long cargoClasePeriodoId);
    void deleteByCargoClasePeriodoId(Long cargoClasePeriodoId);
}
