package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContextoAfipContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.LiquidacionContribucion;

public interface CalcularContextoAfipContribucionUseCase {
    ContextoAfipContribucion calcular(Integer anho, Integer mes, LiquidacionContribucion datos);
}
