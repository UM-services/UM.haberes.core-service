package um.haberes.core.hexagonal.cursos.curso.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso.domain.model.Nivel;
import um.haberes.core.hexagonal.cursos.curso.domain.ports.out.NivelRepository;
import um.haberes.core.hexagonal.cursos.curso.infrastructure.persistence.entity.NivelEntity;
import um.haberes.core.hexagonal.cursos.curso.infrastructure.persistence.repository.JpaNivelRepository;

@Component
@RequiredArgsConstructor
public class JpaNivelRepositoryAdapter implements NivelRepository {
    private final JpaNivelRepository repository;
    @Override public List<Nivel> findAll() { return repository.findAll().stream().map(this::toDomain).toList(); }
    private Nivel toDomain(NivelEntity e) {
        if (e == null) return null;
        return Nivel.builder().nivelId(e.getNivelId()).nombre(e.getNombre())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
