package um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out;

import java.util.List;
import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.general.domain.model.LiquidacionView;

public interface LiquidacionGateway {
    Optional<LiquidacionView> porClaveUnica(Long legajoId, Integer anho, Integer mes);
    List<LiquidacionView> porPeriodo(Integer anho, Integer mes);
}
