package um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.out;

import java.time.OffsetDateTime;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.ProveedorMovimientoOrdenPago;

public interface ProveedorMovimientoOrdenPagoGateway {
    ProveedorMovimientoOrdenPago findByOrdenPago(Integer prefijo, Long numeroComprobante);
    ProveedorMovimientoOrdenPago findLastOrdenPago(Integer prefijo);
    ProveedorMovimientoOrdenPago addOrdenPago(Integer ejercicioId, Integer anho, Integer mes, OffsetDateTime fechaPago, Long numeroComprobante);
}
