package um.haberes.core.hexagonal.liquidaciones.anotador.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.anotador.domain.ports.out.AnotadorPersonaGateway;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasByFiltroUseCase;

@Component
@RequiredArgsConstructor
public class AnotadorPersonaGatewayAdapter implements AnotadorPersonaGateway {
    private final GetPersonasByFiltroUseCase getPersonasByFiltroUseCase;

    @Override
    public List<Long> findLegajoIdsByFiltro(String filtro) {
        return getPersonasByFiltroUseCase.getPersonasByFiltro(filtro).stream()
                .map(p -> p.getLegajoId())
                .toList();
    }
}
