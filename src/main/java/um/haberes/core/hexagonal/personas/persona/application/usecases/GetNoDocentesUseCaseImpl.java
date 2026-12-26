package um.haberes.core.hexagonal.personas.persona.application.usecases;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetNoDocentesUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.NoDocentesOrigenGateway;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.PersonaRepository;

@Component
@RequiredArgsConstructor
public class GetNoDocentesUseCaseImpl implements GetNoDocentesUseCase {

    private final PersonaRepository personaRepository;

    private final NoDocentesOrigenGateway noDocentesOrigenGateway;

    @Override
    public List<Persona> getNoDocentes(Integer anho, Integer mes) {
        List<Integer> categoriaIds = noDocentesOrigenGateway.categoriaIdsNoDocentes();
        List<Long> legajoIdsLiquidados = noDocentesOrigenGateway.legajoIdsLiquidados(anho, mes);
        if (categoriaIds.isEmpty() || legajoIdsLiquidados.isEmpty()) {
            return List.of();
        }
        List<Long> legajoIds = noDocentesOrigenGateway
                .legajoIdsConCargos(legajoIdsLiquidados, categoriaIds, anho, mes);
        if (legajoIds.isEmpty()) {
            return List.of();
        }
        return personaRepository.findAllByLegajoIdsOrderedByLegajoId(legajoIds);
    }
}
