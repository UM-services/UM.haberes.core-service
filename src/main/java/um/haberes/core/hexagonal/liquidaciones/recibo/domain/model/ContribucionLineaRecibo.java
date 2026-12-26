package um.haberes.core.hexagonal.liquidaciones.recibo.domain.model;

import java.math.BigDecimal;

public record ContribucionLineaRecibo(String codigo, String nombre, BigDecimal base, BigDecimal tasa,
                                     BigDecimal importe, String rubro) {
}
