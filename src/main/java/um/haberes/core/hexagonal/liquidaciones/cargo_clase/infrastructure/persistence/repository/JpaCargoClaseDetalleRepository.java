package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.CargoClaseDetalleEntity;

public interface JpaCargoClaseDetalleRepository extends JpaRepository<CargoClaseDetalleEntity, Long> {
    List<CargoClaseDetalleEntity> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<CargoClaseDetalleEntity> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes);
    List<CargoClaseDetalleEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    boolean existsByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<CargoClaseDetalleEntity> findAllByLegajoIdAndAnhoAndMesAndFacultadId(Long legajoId, Integer anho, Integer mes, Integer facultadId);
    List<CargoClaseDetalleEntity> findAllByCargoClaseDetalleIdIn(List<Long> ids);
    List<CargoClaseDetalleEntity> findAllByFacultadIdAndAnhoAndMes(Integer facultadId, Integer anho, Integer mes, Sort sort);
    List<CargoClaseDetalleEntity> findAllByCargoClasePeriodoIdOrderByCargoClaseDetalleId(Long cargoClasePeriodoId);
    List<CargoClaseDetalleEntity> findAllByCargoClaseIdAndAnhoAndMesOrderByLegajoId(Long cargoClaseId, Integer anho, Integer mes);
    Optional<CargoClaseDetalleEntity> findByCargoClaseDetalleId(Long cargoClaseDetalleId);
    void deleteByCargoClaseDetalleId(Long cargoClaseDetalleId);
    void deleteAllByCargoClasePeriodoId(Long cargoClasePeriodoId);
}
