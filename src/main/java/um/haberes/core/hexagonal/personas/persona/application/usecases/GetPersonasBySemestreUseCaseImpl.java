package um.haberes.core.hexagonal.personas.persona.application.usecases;

import java.util.List;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.LiquidacionPersonaLegajosGateway;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasBySemestreUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.PersonaRepository;

@Component
@RequiredArgsConstructor
public class GetPersonasBySemestreUseCaseImpl implements GetPersonasBySemestreUseCase {

    private final PersonaRepository personaRepository;

    private final LiquidacionPersonaLegajosGateway liquidacionGateway;

    @Override
    public List<Persona> getPersonasBySemestre(Integer anho, Integer semestre) {
        List<Long> legajoIds = liquidacionGateway
                .legajosLiquidadosEntre(anho, (semestre - 1) * 6 + 1, semestre * 6);
        return personaRepository.findAllByLegajoIdsOrderedByLegajoId(legajoIds);
    }
}
