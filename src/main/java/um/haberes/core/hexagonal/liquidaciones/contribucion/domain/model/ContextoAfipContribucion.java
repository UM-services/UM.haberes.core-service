package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model;

import java.math.BigDecimal;

public record ContextoAfipContribucion(String cuil, BigDecimal baseImponible1, BigDecimal baseImponible4,
                                       BigDecimal baseImponible5, BigDecimal baseImponible8,
                                       BigDecimal baseImponible9, BigDecimal baseImponible10) {
}
