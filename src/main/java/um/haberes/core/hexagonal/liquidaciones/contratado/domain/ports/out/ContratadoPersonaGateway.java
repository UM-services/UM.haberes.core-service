package um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.ContratadoPersonaDto;

public interface ContratadoPersonaGateway {
    List<ContratadoPersonaDto> findAll();
}
