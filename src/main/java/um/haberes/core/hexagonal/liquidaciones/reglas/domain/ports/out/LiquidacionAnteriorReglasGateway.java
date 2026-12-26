package um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.reglas.domain.model.LiquidacionReglasView;

public interface LiquidacionAnteriorReglasGateway {

    Optional<LiquidacionReglasView> porPeriodoAnterior(Long legajoId, Integer anho, Integer mes);
}
