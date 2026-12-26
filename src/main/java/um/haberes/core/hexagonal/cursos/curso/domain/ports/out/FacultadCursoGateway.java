package um.haberes.core.hexagonal.cursos.curso.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.cursos.curso.domain.model.FacultadResumen;

public interface FacultadCursoGateway {
    Optional<FacultadResumen> porId(Integer facultadId);
}
