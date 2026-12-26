package um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.ItemView;

public interface ItemGateway {
    List<ItemView> porLegajo(Long legajoId, Integer anho, Integer mes);
}
