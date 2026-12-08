package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto;

import java.math.BigDecimal;

public record ContribucionLineaResponse(String codigo, String nombre, String rubro, String tipo,
                                        BigDecimal base, BigDecimal tasa, BigDecimal importeFijo,
                                        BigDecimal importe) {
}
