package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;

public record TotalMensualView(Integer codigoId, BigDecimal total) {
}
