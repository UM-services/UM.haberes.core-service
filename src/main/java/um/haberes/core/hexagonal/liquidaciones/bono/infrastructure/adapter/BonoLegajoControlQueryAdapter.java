package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.LegajoControlQueryPort;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.LegajoControlQueryUseCase;

@Component
@RequiredArgsConstructor
public class BonoLegajoControlQueryAdapter implements LegajoControlQueryPort {
    private final LegajoControlQueryUseCase legajoControlQueryUseCase;

    @Override
    public boolean existsByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return legajoControlQueryUseCase.findOptionalByUnique(legajoId, anho, mes).isPresent();
    }
}
