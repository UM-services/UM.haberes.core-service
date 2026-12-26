package um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;

public interface GetItemsByLegajoIdsAndPeriodoUseCase {
    List<Item> getItemsByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes);
}
