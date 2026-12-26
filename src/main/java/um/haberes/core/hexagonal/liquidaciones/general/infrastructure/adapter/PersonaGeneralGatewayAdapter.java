package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.PersonaView;
import um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out.PersonaGateway;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasLiquidablesUseCase;

@Component
@RequiredArgsConstructor
public class PersonaGeneralGatewayAdapter implements PersonaGateway {

    private final GetPersonasLiquidablesUseCase getPersonasLiquidablesUseCase;

    @Override
    public List<PersonaView> liquidables() {
        return getPersonasLiquidablesUseCase.getPersonasLiquidables().stream()
                .map(persona -> new PersonaView(persona.getLegajoId(), persona.getDocumento(),
                        persona.getApellido(), persona.getNombre(), persona.getEstado(),
                        persona.getLiquida(), persona.getDependenciaId(), persona.getSalida()))
                .toList();
    }
}
