package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record ContribucionLegajoResponse(Long legajoId, String cuil, String apellidoNombre,
                                         BigDecimal base1, BigDecimal base5, BigDecimal base8,
                                         BigDecimal base9, List<ContribucionLineaResponse> lineas,
                                         BigDecimal total) {
}
