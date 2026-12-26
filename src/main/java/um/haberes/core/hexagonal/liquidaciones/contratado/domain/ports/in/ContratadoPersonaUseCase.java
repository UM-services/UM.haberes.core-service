package um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.ContratadoPersonaDto;

public interface ContratadoPersonaUseCase {
    List<ContratadoPersonaDto> findAll();
}
