package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.ItemQueryPort;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByPeriodoAndLegajoUseCase;

@Component
@RequiredArgsConstructor
public class BonoItemQueryAdapter implements ItemQueryPort {
    private static final int EXISTS_LIMIT = 1;
    private final GetItemsByPeriodoAndLegajoUseCase itemsUseCase;

    @Override
    public boolean existsByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return !itemsUseCase.getItemsByPeriodoAndLegajo(anho, mes, legajoId, EXISTS_LIMIT).isEmpty();
    }
}
