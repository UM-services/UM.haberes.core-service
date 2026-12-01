package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

import java.math.BigDecimal;

public record AsientoSueldosLineaRequest(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe,
        String concepto,
        Boolean ajustable,
        BigDecimal importeOriginal) {
}
