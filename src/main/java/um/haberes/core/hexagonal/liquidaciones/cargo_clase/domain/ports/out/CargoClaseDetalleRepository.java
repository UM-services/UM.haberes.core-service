package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle;

public interface CargoClaseDetalleRepository {
    List<CargoClaseDetalle> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<CargoClaseDetalle> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes);
    List<CargoClaseDetalle> findAllByAnhoAndMes(Integer anho, Integer mes);
    boolean existsByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<CargoClaseDetalle> findAllByLegajoIdAndAnhoAndMesAndFacultadId(Long legajoId, Integer anho, Integer mes, Integer facultadId);
    List<CargoClaseDetalle> findAllByCargoClaseDetalleIdIn(List<Long> ids);
    List<CargoClaseDetalle> findAllByFacultadIdAndAnhoAndMes(Integer facultadId, Integer anho, Integer mes);
    List<CargoClaseDetalle> findAllByCargoClasePeriodoIdOrderByCargoClaseDetalleId(Long cargoClasePeriodoId);
    List<CargoClaseDetalle> findAllByCargoClaseIdAndAnhoAndMesOrderByLegajoId(Long cargoClaseId, Integer anho, Integer mes);
    Optional<CargoClaseDetalle> findByCargoClaseDetalleId(Long cargoClaseDetalleId);
    List<CargoClaseDetalle> saveAll(List<CargoClaseDetalle> detalles);
    CargoClaseDetalle save(CargoClaseDetalle detalle);
    void deleteByCargoClaseDetalleId(Long cargoClaseDetalleId);
    void deleteAllByCargoClasePeriodoId(Long cargoClasePeriodoId);
}
