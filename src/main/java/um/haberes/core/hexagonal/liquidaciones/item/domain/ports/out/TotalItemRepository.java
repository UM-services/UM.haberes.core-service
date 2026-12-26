package um.haberes.core.hexagonal.liquidaciones.item.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.TotalItem;

public interface TotalItemRepository {
    List<TotalItem> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<TotalItem> findByAnhoAndMesAndCodigoId(Integer anho, Integer mes, Integer codigoId);
}
