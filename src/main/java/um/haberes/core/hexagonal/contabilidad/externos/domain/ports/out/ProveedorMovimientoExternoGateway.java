package um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out;

import um.haberes.core.hexagonal.contabilidad.externos.domain.model.ProveedorMovimiento;

public interface ProveedorMovimientoExternoGateway {
    ProveedorMovimiento findByOrdenPago(Integer prefijo, Long numeroComprobante);
    ProveedorMovimiento findLastOrdenPago(Integer prefijo);
    ProveedorMovimiento add(ProveedorMovimiento proveedorMovimiento);
}
