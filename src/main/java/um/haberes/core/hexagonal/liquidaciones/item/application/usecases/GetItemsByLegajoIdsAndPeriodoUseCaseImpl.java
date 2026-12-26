package um.haberes.core.hexagonal.liquidaciones.item.application.usecases;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoIdsAndPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.out.ItemRepository;

@Component
@RequiredArgsConstructor
public class GetItemsByLegajoIdsAndPeriodoUseCaseImpl implements GetItemsByLegajoIdsAndPeriodoUseCase {
    private final ItemRepository repository;
    @Override
    public List<Item> getItemsByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes) {
        if (legajoIds == null || legajoIds.isEmpty()) return List.of();
        return repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes);
    }
}
