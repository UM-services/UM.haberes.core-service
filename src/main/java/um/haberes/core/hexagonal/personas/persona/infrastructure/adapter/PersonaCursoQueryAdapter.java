package um.haberes.core.hexagonal.personas.persona.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso.domain.ports.in.GetCursosByFacultadIdUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.CursoRepository;

@Component
@RequiredArgsConstructor
public class PersonaCursoQueryAdapter implements CursoRepository {
    private final GetCursosByFacultadIdUseCase cursosUseCase;

    @Override
    public List<Long> findCursoIdsByFacultadId(Integer facultadId) {
        return cursosUseCase.getCursosByFacultadId(facultadId).stream()
                .map(curso -> curso.getCursoId()).toList();
    }
}
