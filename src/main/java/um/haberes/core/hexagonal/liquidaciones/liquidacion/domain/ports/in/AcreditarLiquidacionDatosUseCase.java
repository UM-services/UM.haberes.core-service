package um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Acreditación de una liquidación identificada por datos planos, sin exponer su modelo. */
public interface AcreditarLiquidacionDatosUseCase {

    void acreditar(Datos datos);

    record Datos(Long liquidacionId, Long legajoId, Integer anho, Integer mes,
                 OffsetDateTime fechaLiquidacion, Integer dependenciaId, String salida,
                 BigDecimal totalRemunerativo, BigDecimal totalNoRemunerativo, BigDecimal totalDeduccion,
                 BigDecimal totalNeto, Byte bloqueado, Integer estado, String liquida,
                 OffsetDateTime fechaAcreditacion) {
    }
}
