package um.haberes.core.hexagonal.cursos.curso.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.cursos.curso.domain.model.Nivel;

public interface GetNivelUseCase {
    List<Nivel> findAll();
}
