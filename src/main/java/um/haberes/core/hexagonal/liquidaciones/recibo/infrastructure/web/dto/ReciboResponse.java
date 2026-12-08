package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido;

public record ReciboResponse(Long reciboId, String numero, Integer secuencia, Long legajoId,
                             Integer anho, Integer mes, String tipo, String estado,
                             OffsetDateTime fechaEmision, String hashContenido,
                             String codigoVerificacion, BigDecimal totalRemunerativo,
                             BigDecimal totalNoRemunerativo, BigDecimal totalDeduccion,
                             BigDecimal totalNeto, BigDecimal totalContribuciones,
                             ReciboContenido contenido) {
}
