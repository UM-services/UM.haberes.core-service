package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

import java.math.BigDecimal;

public record AdvertenciaAsientoSueldosResponse(String codigo, String mensaje, BigDecimal numeroCuenta) {
}
