package um.haberes.core.hexagonal.liquidaciones.contratado.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.ContratadoPersonaDto;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.out.ContratadoPersonaGateway;
import um.haberes.core.hexagonal.liquidaciones.contratado.infrastructure.client.ContratadoPersonaClient;

@Component
@RequiredArgsConstructor
public class ContratadoPersonaGatewayAdapter implements ContratadoPersonaGateway {
    private final ContratadoPersonaClient client;

    @Override
    public List<ContratadoPersonaDto> findAll() {
        return client.findAll();
    }
}
