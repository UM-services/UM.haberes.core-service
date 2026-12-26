package um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ItemLiquidacionView;

public interface ItemGateway {
    List<ItemLiquidacionView> porPeriodo(Integer anho, Integer mes);
}
