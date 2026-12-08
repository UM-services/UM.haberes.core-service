package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record ConciliacionResponse(Integer anho, Integer mes, BigDecimal totalCalculado,
                                   BigDecimal totalF931, BigDecimal diferencia,
                                   BigDecimal tolerancia, String estado,
                                   List<ContribucionLegajoResponse> legajos) {
}
