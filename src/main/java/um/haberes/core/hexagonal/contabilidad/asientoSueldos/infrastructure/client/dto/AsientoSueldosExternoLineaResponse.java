package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.client.dto;

import java.math.BigDecimal;

public record AsientoSueldosExternoLineaResponse(BigDecimal numeroCuenta, String nombreCuenta, Byte debita,
                                                 BigDecimal importe, String concepto) {
}
