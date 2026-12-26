package um.haberes.core.hexagonal.cursos.curso.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.cursos.curso.domain.model.Nivel;

public interface NivelRepository {
    List<Nivel> findAll();
}
