package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClaseDetalleRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClasePeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClaseRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.CargoClaseDetalleEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository.JpaCargoClaseDetalleRepository;

@Component
@RequiredArgsConstructor
public class JpaCargoClaseDetalleRepositoryAdapter implements CargoClaseDetalleRepository {
    private final JpaCargoClaseDetalleRepository repository;
    private final CargoClasePeriodoRepository cargoClasePeriodoRepository;
    private final CargoClaseRepository cargoClaseRepository;

    @Override public List<CargoClaseDetalle> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return mapAll(repository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes));
    }
    @Override public List<CargoClaseDetalle> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes) {
        return mapAll(repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes));
    }
    @Override public List<CargoClaseDetalle> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return mapAll(repository.findAllByAnhoAndMes(anho, mes));
    }
    @Override public boolean existsByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return repository.existsByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }
    @Override public List<CargoClaseDetalle> findAllByLegajoIdAndAnhoAndMesAndFacultadId(Long legajoId, Integer anho, Integer mes, Integer facultadId) {
        return mapAll(repository.findAllByLegajoIdAndAnhoAndMesAndFacultadId(legajoId, anho, mes, facultadId));
    }
    @Override public List<CargoClaseDetalle> findAllByCargoClaseDetalleIdIn(List<Long> ids) {
        return mapAll(repository.findAllByCargoClaseDetalleIdIn(ids));
    }
    @Override public List<CargoClaseDetalle> findAllByFacultadIdAndAnhoAndMes(Integer facultadId, Integer anho, Integer mes) {
        return mapAll(repository.findAllByFacultadIdAndAnhoAndMes(facultadId, anho, mes,
                Sort.by("geograficaId").ascending().and(Sort.by("legajoId").ascending())));
    }
    @Override public List<CargoClaseDetalle> findAllByCargoClasePeriodoIdOrderByCargoClaseDetalleId(Long cargoClasePeriodoId) {
        return mapAll(repository.findAllByCargoClasePeriodoIdOrderByCargoClaseDetalleId(cargoClasePeriodoId));
    }
    @Override public List<CargoClaseDetalle> findAllByCargoClaseIdAndAnhoAndMesOrderByLegajoId(Long cargoClaseId, Integer anho, Integer mes) {
        return mapAll(repository.findAllByCargoClaseIdAndAnhoAndMesOrderByLegajoId(cargoClaseId, anho, mes));
    }
    @Override public Optional<CargoClaseDetalle> findByCargoClaseDetalleId(Long cargoClaseDetalleId) {
        return repository.findByCargoClaseDetalleId(cargoClaseDetalleId).map(this::toDomain);
    }
    @Override public List<CargoClaseDetalle> saveAll(List<CargoClaseDetalle> detalles) {
        return mapAll(repository.saveAll(detalles.stream().map(this::toEntity).toList()));
    }
    @Override public CargoClaseDetalle save(CargoClaseDetalle detalle) {
        return toDomain(repository.save(toEntity(detalle)));
    }
    @Override public void deleteByCargoClaseDetalleId(Long cargoClaseDetalleId) {
        repository.deleteByCargoClaseDetalleId(cargoClaseDetalleId);
    }
    @Override public void deleteAllByCargoClasePeriodoId(Long cargoClasePeriodoId) {
        repository.deleteAllByCargoClasePeriodoId(cargoClasePeriodoId);
    }

    private List<CargoClaseDetalle> mapAll(List<CargoClaseDetalleEntity> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        List<Long> periodoIds = entities.stream().map(CargoClaseDetalleEntity::getCargoClasePeriodoId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClasePeriodo> periodos =
                periodoIds.isEmpty() ? Map.of()
                        : cargoClasePeriodoRepository.findAllByCargoClasePeriodoIds(periodoIds).stream()
                                .collect(Collectors.toMap(
                                        um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClasePeriodo::getCargoClasePeriodoId,
                                        x -> x, (a, b) -> a));
        List<Long> cargoClaseIds = entities.stream().map(CargoClaseDetalleEntity::getCargoClaseId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase> cargos =
                cargoClaseIds.isEmpty() ? Map.of()
                        : cargoClaseRepository.findAllByCargoClaseIds(cargoClaseIds).stream()
                                .collect(Collectors.toMap(
                                        um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase::getCargoClaseId,
                                        x -> x, (a, b) -> a));
        return entities.stream().map(e -> toDomain(e,
                e.getCargoClasePeriodoId() == null ? null : periodos.get(e.getCargoClasePeriodoId()),
                e.getCargoClaseId() == null ? null : cargos.get(e.getCargoClaseId()))).toList();
    }

    private CargoClaseDetalle toDomain(CargoClaseDetalleEntity e) {
        if (e == null) return null;
        var p = e.getCargoClasePeriodoId() == null ? null : cargoClasePeriodoRepository.findByCargoClasePeriodoId(e.getCargoClasePeriodoId()).orElse(null);
        var cargoClase = e.getCargoClaseId() == null ? null : cargoClaseRepository.findByCargoClaseId(e.getCargoClaseId()).orElse(null);
        return toDomain(e, p, cargoClase);
    }

    private CargoClaseDetalle toDomain(CargoClaseDetalleEntity e,
            um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClasePeriodo p,
            um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase cargoClase) {
        if (e == null) return null;
        return CargoClaseDetalle.builder().cargoClaseDetalleId(e.getCargoClaseDetalleId()).legajoId(e.getLegajoId())
                .anho(e.getAnho()).mes(e.getMes()).cargoClaseId(e.getCargoClaseId()).dependenciaId(e.getDependenciaId())
                .facultadId(e.getFacultadId()).geograficaId(e.getGeograficaId()).horas(e.getHoras())
                .valorHora(e.getValorHora()).aplicaAdicional(e.getAplicaAdicional())
                .cargoClasePeriodoId(e.getCargoClasePeriodoId()).liquidado(e.getLiquidado())
                .persona(p == null ? null : p.getPersona()).cargoClase(cargoClase)
                .dependencia(p == null ? null : p.getDependencia()).facultad(p == null ? null : p.getFacultad())
                .geografica(p == null ? null : p.getGeografica()).cargoClasePeriodo(p)
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }

    private CargoClaseDetalleEntity toEntity(CargoClaseDetalle d) {
        CargoClaseDetalleEntity e = new CargoClaseDetalleEntity();
        e.setCargoClaseDetalleId(d.getCargoClaseDetalleId()); e.setLegajoId(d.getLegajoId());
        e.setAnho(d.getAnho()); e.setMes(d.getMes()); e.setCargoClaseId(d.getCargoClaseId());
        e.setDependenciaId(d.getDependenciaId()); e.setFacultadId(d.getFacultadId()); e.setGeograficaId(d.getGeograficaId());
        e.setHoras(d.getHoras()); e.setValorHora(d.getValorHora()); e.setAplicaAdicional(d.getAplicaAdicional());
        e.setCargoClasePeriodoId(d.getCargoClasePeriodoId()); e.setLiquidado(d.getLiquidado());
        return e;
    }
}
