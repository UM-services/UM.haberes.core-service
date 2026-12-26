package um.haberes.core.hexagonal.liquidaciones.reglas.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.model.PersonaReglasView;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.PersonaElegibilidadReglasGateway;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.MarcarPersonaNoLiquidaUseCase;

@Component
@RequiredArgsConstructor
public class PersonaElegibilidadReglasGatewayAdapter implements PersonaElegibilidadReglasGateway {

    private final GetPersonaByLegajoUseCase getPersonaByLegajoUseCase;
    private final MarcarPersonaNoLiquidaUseCase marcarPersonaNoLiquidaUseCase;

    @Override
    public Optional<PersonaReglasView> porLegajo(Long legajoId) {
        return getPersonaByLegajoUseCase.getPersonaByLegajo(legajoId)
                .map(persona -> new PersonaReglasView(persona.getEstado(), persona.getLiquida()));
    }

    @Override
    public void marcarNoLiquida(Long legajoId) {
        marcarPersonaNoLiquidaUseCase.marcarNoLiquida(legajoId);
    }
}
