package um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in;

import java.time.OffsetDateTime;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.ProveedorMovimiento;

public interface GetProveedorMovimientoExternoUseCase {
    ProveedorMovimiento findByOrdenPago(Integer prefijo, Long numeroComprobante);
    ProveedorMovimiento findLastOrdenPago(Integer prefijo);
    ProveedorMovimiento add(ProveedorMovimiento proveedorMovimiento);
    ProveedorMovimiento registrarOrdenPago(Integer ejercicioId, Integer anho, Integer mes, OffsetDateTime fechaPago, Long numeroComprobante);
}
