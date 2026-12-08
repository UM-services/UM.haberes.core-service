package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ReciboResumenResponse(Long reciboId, String numero, Long legajoId, Integer anho,
                                    Integer mes, String tipo, String estado,
                                    OffsetDateTime fechaEmision, BigDecimal totalNeto,
                                    BigDecimal totalContribuciones, String codigoVerificacion) {
}
