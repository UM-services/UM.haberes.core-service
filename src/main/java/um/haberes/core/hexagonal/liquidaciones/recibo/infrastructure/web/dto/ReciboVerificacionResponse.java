package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto;

import java.math.BigDecimal;

public record ReciboVerificacionResponse(String numero, Long legajoId, Integer anho, Integer mes,
                                         String tipo, String estado, BigDecimal totalNeto,
                                         String hashContenido) {
}
