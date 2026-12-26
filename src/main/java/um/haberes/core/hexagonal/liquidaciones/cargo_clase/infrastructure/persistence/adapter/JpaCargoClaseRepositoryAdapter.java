package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.Clase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClaseRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.ClaseRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.CargoClaseEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository.JpaCargoClaseRepository;

@Component
@RequiredArgsConstructor
public class JpaCargoClaseRepositoryAdapter implements CargoClaseRepository {
    private final JpaCargoClaseRepository repository;
    private final ClaseRepository claseRepository;

    @Override public List<CargoClase> findAll() { return repository.findAll().stream().map(this::toDomain).toList(); }
    @Override public Optional<CargoClase> findByCargoClaseId(Long cargoClaseId) { return repository.findByCargoClaseId(cargoClaseId).map(this::toDomain); }
    @Override public List<CargoClase> findAllByCargoClaseIds(List<Long> cargoClaseIds) {
        if (cargoClaseIds == null || cargoClaseIds.isEmpty()) return List.of();
        var entities = repository.findAllById(cargoClaseIds);
        List<Integer> claseIds = entities.stream().map(CargoClaseEntity::getClaseId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Integer, Clase> clases = claseIds.isEmpty() ? Map.of()
                : claseRepository.findAllByClaseIds(claseIds).stream()
                        .collect(Collectors.toMap(Clase::getClaseId, c -> c, (a, b) -> a));
        return entities.stream().map(e -> toDomain(e,
                e.getClaseId() == null ? null : clases.get(e.getClaseId()))).toList();
    }
    @Override public CargoClase save(CargoClase c) {
        CargoClaseEntity entity = repository.findByCargoClaseId(c.getCargoClaseId()).orElseGet(CargoClaseEntity::new);
        entity.setCargoClaseId(c.getCargoClaseId()); entity.setNombre(c.getNombre()); entity.setClaseId(c.getClaseId());
        return toDomain(repository.save(entity), c.getClase());
    }
    private CargoClase toDomain(CargoClaseEntity e) {
        if (e == null) return null;
        var clase = e.getClaseId() == null ? null : claseRepository.findByClaseId(e.getClaseId()).orElse(null);
        return toDomain(e, clase);
    }
    private CargoClase toDomain(CargoClaseEntity e, um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.Clase clase) {
        if (e == null) return null;
        return CargoClase.builder().cargoClaseId(e.getCargoClaseId()).nombre(e.getNombre()).claseId(e.getClaseId())
                .clase(clase).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
