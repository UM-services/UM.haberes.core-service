package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.client.dto;

import java.math.BigDecimal;

public record AsientoSueldosExternoLinea(BigDecimal numeroCuenta, Byte debita, BigDecimal importe, String concepto) {
}
