package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos de la acreditación del período relevantes para el asiento. */
public record AcreditacionPeriodo(
        Long acreditacionId,
        LocalDate fechaContable,
        Integer ordenContable,
        BigDecimal sueldosOriginal,
        BigDecimal sueldosAjustados,
        BigDecimal contribucionesPatronales) {
}
