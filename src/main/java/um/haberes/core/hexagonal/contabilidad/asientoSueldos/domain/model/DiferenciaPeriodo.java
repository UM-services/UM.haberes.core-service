package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;

/** Diferencia de imputación de un legajo en el período. */
public record DiferenciaPeriodo(Long legajoId, BigDecimal diferencia, BigDecimal acumulado) {
}
