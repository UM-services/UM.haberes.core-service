package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;

/**
 * Línea del asiento de sueldos.
 *
 * @param ajustable       true sólo en las líneas que salen de {@code vw_imputado_sueldo}
 * @param importeOriginal importe antes de aplicar el ajuste (idempotente al reajustar)
 */
public record AsientoSueldosLinea(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe,
        String concepto,
        boolean ajustable,
        BigDecimal importeOriginal) {

    public static AsientoSueldosLinea de(BigDecimal numeroCuenta, String nombreCuenta, Byte debita,
            BigDecimal importe, String concepto) {
        return new AsientoSueldosLinea(numeroCuenta, nombreCuenta, debita, importe, concepto, false, importe);
    }
}
