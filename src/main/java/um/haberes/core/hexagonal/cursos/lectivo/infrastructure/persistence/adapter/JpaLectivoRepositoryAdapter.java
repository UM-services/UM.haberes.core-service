package um.haberes.core.hexagonal.cursos.lectivo.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.lectivo.domain.model.Lectivo;
import um.haberes.core.hexagonal.cursos.lectivo.domain.ports.out.LectivoRepository;
import um.haberes.core.hexagonal.cursos.lectivo.infrastructure.persistence.entity.LectivoEntity;
import um.haberes.core.hexagonal.cursos.lectivo.infrastructure.persistence.repository.JpaLectivoRepository;

@Component
@RequiredArgsConstructor
public class JpaLectivoRepositoryAdapter implements LectivoRepository {
    private final JpaLectivoRepository repository;
    @Override public List<Lectivo> findAll() { return repository.findAll().stream().map(this::toDomain).toList(); }
    @Override public List<Lectivo> findAllReverse() { return repository.findAll(Sort.by("lectivoId").descending()).stream().map(this::toDomain).toList(); }
    @Override public Optional<Lectivo> findByLectivoId(Integer id) { return repository.findByLectivoId(id).map(this::toDomain); }
    @Override public List<Lectivo> saveAll(List<Lectivo> lectivos) {
        return repository.saveAll(lectivos.stream().map(this::toEntity).toList()).stream().map(this::toDomain).toList();
    }
    private LectivoEntity toEntity(Lectivo d) {
        if (d == null) return null;
        return new LectivoEntity(d.getLectivoId(), d.getNombre(), d.getFechaInicio(), d.getFechaFinal(), d.getReducido());
    }
    private Lectivo toDomain(LectivoEntity e) {
        if (e == null) return null;
        return Lectivo.builder().lectivoId(e.getLectivoId()).nombre(e.getNombre()).fechaInicio(e.getFechaInicio())
                .fechaFinal(e.getFechaFinal()).reducido(e.getReducido())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
