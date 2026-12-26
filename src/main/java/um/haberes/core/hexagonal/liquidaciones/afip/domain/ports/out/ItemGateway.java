package um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ItemLiquidacionView;

public interface ItemGateway {
    List<ItemLiquidacionView> porCodigos(List<Integer> codigoIds, Integer anho, Integer mes);
}
