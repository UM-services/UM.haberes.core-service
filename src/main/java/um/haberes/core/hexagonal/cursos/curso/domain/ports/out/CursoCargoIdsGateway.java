package um.haberes.core.hexagonal.cursos.curso.domain.ports.out;

import java.util.List;

public interface CursoCargoIdsGateway {
    List<Long> cursoIdsPorPeriodo(Integer anho, Integer mes);
}
