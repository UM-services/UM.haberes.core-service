package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model;

import java.math.BigDecimal;

public record ContribucionLinea(String codigo, String nombre, RubroContribucion rubro,
                                TipoContribucion tipo, BigDecimal base, BigDecimal tasa,
                                BigDecimal importeFijo, BigDecimal importe) {
}
