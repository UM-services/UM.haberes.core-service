package um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface GenerarOrdenPagoBancarioUseCase {
    Boolean generarOrdenPago(Integer anho, Integer mes, OffsetDateTime fechaPago, BigDecimal totalSantander,
                             BigDecimal totalOtrosBancos, boolean individual, Integer prefijo);
}
