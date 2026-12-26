package um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.CursoCargoContratadoDto;

public interface CursoCargoContratadoUseCase {
    List<CursoCargoContratadoDto> findAllByCurso(Long cursoId, Integer anho, Integer mes);
}
