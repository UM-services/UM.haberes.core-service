package um.haberes.core.model.extern;

import java.math.BigDecimal;
import java.util.List;

/** Línea del asiento de sueldos que se envía a tesoreria-core. */
public record AsientoSueldosExternoLinea(
        BigDecimal numeroCuenta,
        Byte debita,
        BigDecimal importe,
        String concepto) {
}
