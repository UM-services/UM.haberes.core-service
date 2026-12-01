package um.haberes.core.model.extern;

import java.math.BigDecimal;

/** Línea del asiento de sueldos devuelta por tesoreria-core. */
public record AsientoSueldosExternoLineaResponse(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe,
        String concepto) {
}
