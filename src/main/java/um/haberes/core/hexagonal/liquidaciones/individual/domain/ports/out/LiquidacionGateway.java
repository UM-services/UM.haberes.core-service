package um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.LiquidacionView;

public interface LiquidacionGateway {
    Optional<LiquidacionView> porClaveUnica(Long legajoId, Integer anho, Integer mes);
}
