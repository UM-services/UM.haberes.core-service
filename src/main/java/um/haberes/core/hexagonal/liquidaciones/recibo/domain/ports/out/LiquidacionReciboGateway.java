package um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.LiquidacionReciboView;

public interface LiquidacionReciboGateway {

    Optional<LiquidacionReciboView> porPeriodoLegajo(Integer anho, Integer mes, Long legajoId, Integer limit);
}
