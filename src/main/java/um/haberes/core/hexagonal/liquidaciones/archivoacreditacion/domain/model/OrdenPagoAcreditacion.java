package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Estado de la orden de pago del período y de los archivos que la alimentan. */
public record OrdenPagoAcreditacion(Integer anho, Integer mes, LocalDate fechaPago,
        List<ResumenArchivoAcreditacion> bancos, boolean existe, Long acreditacionPagoId,
        Integer puntoVenta, Long numeroComprobante, BigDecimal totalSantander, BigDecimal totalOtrosBancos) {
}
