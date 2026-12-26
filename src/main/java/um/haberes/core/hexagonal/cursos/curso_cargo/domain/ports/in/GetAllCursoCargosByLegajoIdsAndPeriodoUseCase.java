package um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo;

public interface GetAllCursoCargosByLegajoIdsAndPeriodoUseCase {
    List<CursoCargo> getAllCursoCargosByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes);
}
