package um.haberes.core.hexagonal.liquidaciones.individual.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record LiquidacionView(Long liquidacionId, Long legajoId, Integer anho, Integer mes, Byte bloqueado,
                              Integer estado, String liquida, BigDecimal totalRemunerativo,
                              BigDecimal totalNoRemunerativo, BigDecimal totalDeduccion,
                              BigDecimal totalNeto, OffsetDateTime fechaLiquidacion,
                              OffsetDateTime fechaAcreditacion, Integer dependenciaId, String salida) {
}
