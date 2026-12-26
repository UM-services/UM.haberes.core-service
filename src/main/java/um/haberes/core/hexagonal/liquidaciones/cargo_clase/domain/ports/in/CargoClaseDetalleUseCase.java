package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle;

public interface CargoClaseDetalleUseCase {
    List<CargoClaseDetalle> findAllByLegajo(Long legajoId, Integer anho, Integer mes);
    boolean existsByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<CargoClaseDetalle> findAllByLegajoAndFacultad(Long legajoId, Integer anho, Integer mes, Integer facultadId);
    List<CargoClaseDetalle> findAllByFacultad(Integer facultadId, Integer anho, Integer mes);
    List<CargoClaseDetalle> findAllByPeriodo(Integer anho, Integer mes);
    List<CargoClaseDetalle> findAllByCargoClaseDetalleIdIn(List<Long> ids);
    List<CargoClaseDetalle> findAllByCargoClasePeriodo(Long cargoClasePeriodoId);
    List<CargoClaseDetalle> findAllByCargoClase(Long cargoClaseId, Integer anho, Integer mes);
    List<CargoClaseDetalle> findAllByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes);
    List<CargoClaseDetalle> saveAll(List<CargoClaseDetalle> detalles);
    CargoClaseDetalle add(CargoClaseDetalle detalle);
    CargoClaseDetalle update(CargoClaseDetalle detalle, Long cargoClaseDetalleId);
    void delete(Long cargoClaseDetalleId);
    void deleteAllByCargoClasePeriodoId(Long cargoClasePeriodoId);
}
