package um.haberes.core.hexagonal.liquidaciones.contratado.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.ContratadoPersonaDto;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.in.ContratadoPersonaUseCase;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.out.ContratadoPersonaGateway;

@Service
@RequiredArgsConstructor
public class ContratadoPersonaService implements ContratadoPersonaUseCase {
    private final ContratadoPersonaGateway gateway;

    @Override
    public List<ContratadoPersonaDto> findAll() {
        return gateway.findAll();
    }
}
