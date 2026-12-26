package um.haberes.core.hexagonal.liquidaciones.contratado.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.CursoCargoContratadoDto;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.out.CursoCargoContratadoGateway;
import um.haberes.core.hexagonal.liquidaciones.contratado.infrastructure.client.CursoCargoContratadoClient;

@Component
@RequiredArgsConstructor
public class CursoCargoContratadoGatewayAdapter implements CursoCargoContratadoGateway {
    private final CursoCargoContratadoClient client;

    @Override
    public List<CursoCargoContratadoDto> findAllByCurso(Long cursoId, Integer anho, Integer mes) {
        return client.findAllByCurso(cursoId, anho, mes);
    }

    @Override
    public List<CursoCargoContratadoDto> findAllByPersona(BigDecimal personaId, Integer documentoId, Integer anho, Integer mes) {
        return client.findAllByPersona(personaId, documentoId, anho, mes);
    }
}
