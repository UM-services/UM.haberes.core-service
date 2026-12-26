package um.haberes.core.hexagonal.cursos.curso.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.cursos.curso.domain.model.GeograficaResumen;

public interface GeograficaCursoGateway {
    Optional<GeograficaResumen> porId(Integer geograficaId);
}
