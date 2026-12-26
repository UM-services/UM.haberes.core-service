package um.haberes.core.hexagonal.liquidaciones.situacion.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.situacion.domain.model.Situacion;
import um.haberes.core.hexagonal.liquidaciones.situacion.domain.ports.out.SituacionRepository;
import um.haberes.core.hexagonal.liquidaciones.situacion.infrastructure.persistence.entity.SituacionEntity;
import um.haberes.core.hexagonal.liquidaciones.situacion.infrastructure.persistence.repository.JpaSituacionRepository;

@Component
@RequiredArgsConstructor
public class SituacionRepositoryAdapter implements SituacionRepository {
    private final JpaSituacionRepository repository;
    @Override public List<Situacion> findAll() { return repository.findAll().stream().map(this::toDomain).toList(); }
    @Override public Optional<Situacion> findById(Integer id) { return repository.findById(id).map(this::toDomain); }
    private Situacion toDomain(SituacionEntity e) {
        if (e == null) return null;
        return Situacion.builder().situacionId(e.getSituacionId()).nombre(e.getNombre())
                .interino(e.getInterino()).ordinario(e.getOrdinario()).planta(e.getPlanta())
                .contratado(e.getContratado()).secundario(e.getSecundario())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
