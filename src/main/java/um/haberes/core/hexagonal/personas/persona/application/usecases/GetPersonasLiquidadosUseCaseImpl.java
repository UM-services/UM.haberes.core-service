package um.haberes.core.hexagonal.personas.persona.application.usecases;

import java.util.List;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.LiquidacionPersonaLegajosGateway;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasLiquidadosUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.PersonaRepository;

@Component
@RequiredArgsConstructor
public class GetPersonasLiquidadosUseCaseImpl implements GetPersonasLiquidadosUseCase {

    private final PersonaRepository personaRepository;

    private final LiquidacionPersonaLegajosGateway liquidacionGateway;

    @Override
    public List<Persona> getPersonasLiquidados(Integer anho, Integer mes) {
        List<Long> legajoIds = liquidacionGateway.legajosLiquidados(anho, mes);
        return personaRepository.findAllByLegajoIdsOrderedByNombre(legajoIds);
    }
}
