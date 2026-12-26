package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.LiquidacionContribucionDatos;

public interface LiquidacionContribucionGateway {

    List<LiquidacionContribucionDatos> porPeriodo(Integer anho, Integer mes);

    List<LiquidacionContribucionDatos> porPeriodoYLegajos(Integer anho, Integer mes, List<Long> legajoIds);
}
