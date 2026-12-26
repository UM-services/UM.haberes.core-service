package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.Clase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.ClaseRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.ClaseEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository.JpaClaseRepository;

@Component
@RequiredArgsConstructor
public class JpaClaseRepositoryAdapter implements ClaseRepository {
    private final JpaClaseRepository repository;
    @Override public List<Clase> findAll() { return repository.findAll().stream().map(this::toDomain).toList(); }
    @Override public Optional<Clase> findLast() { return repository.findTopByOrderByClaseIdDesc().map(this::toDomain); }
    @Override public Optional<Clase> findByClaseId(Integer claseId) { return repository.findByClaseId(claseId).map(this::toDomain); }
    @Override public List<Clase> findAllByClaseIds(List<Integer> claseIds) {
        if (claseIds == null || claseIds.isEmpty()) return List.of();
        return repository.findAllById(claseIds).stream().map(this::toDomain).toList();
    }
    @Override public Clase save(Clase clase) {
        ClaseEntity entity = repository.findByClaseId(clase.getClaseId()).orElseGet(ClaseEntity::new);
        entity.setClaseId(clase.getClaseId()); entity.setNombre(clase.getNombre()); entity.setValorHora(clase.getValorHora());
        return toDomain(repository.save(entity));
    }
    @Override public void deleteById(Integer claseId) { repository.deleteById(claseId); }
    private Clase toDomain(ClaseEntity e) {
        if (e == null) return null;
        return Clase.builder().claseId(e.getClaseId()).nombre(e.getNombre()).valorHora(e.getValorHora())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
