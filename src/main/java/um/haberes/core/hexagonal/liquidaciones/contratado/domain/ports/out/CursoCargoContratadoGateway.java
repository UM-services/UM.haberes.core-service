package um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.out;

import java.math.BigDecimal;
import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.CursoCargoContratadoDto;

public interface CursoCargoContratadoGateway {
    List<CursoCargoContratadoDto> findAllByCurso(Long cursoId, Integer anho, Integer mes);
    List<CursoCargoContratadoDto> findAllByPersona(BigDecimal personaId, Integer documentoId, Integer anho, Integer mes);
}
