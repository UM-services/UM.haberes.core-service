package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

import java.math.BigDecimal;

public record AsientoSueldosLineaResponse(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe,
        String concepto,
        boolean ajustable) {
}
