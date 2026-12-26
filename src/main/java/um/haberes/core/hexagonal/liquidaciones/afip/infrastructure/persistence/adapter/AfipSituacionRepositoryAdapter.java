package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.AfipSituacion;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out.AfipSituacionRepository;
import um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.persistence.entity.AfipSituacionEntity;
import um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.persistence.repository.JpaAfipSituacionRepository;

@Component
@RequiredArgsConstructor
public class AfipSituacionRepositoryAdapter implements AfipSituacionRepository {
    private final JpaAfipSituacionRepository repository;

    @Override public List<AfipSituacion> findAll() { return repository.findAll().stream().map(this::toDomain).toList(); }
    @Override public Optional<AfipSituacion> findByAfipSituacionId(Integer id) { return repository.findByAfipSituacionId(id).map(this::toDomain); }
    private AfipSituacion toDomain(AfipSituacionEntity e) {
        if (e == null) return null;
        return AfipSituacion.builder().afipSituacionId(e.getAfipSituacionId()).descripcion(e.getDescripcion())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
