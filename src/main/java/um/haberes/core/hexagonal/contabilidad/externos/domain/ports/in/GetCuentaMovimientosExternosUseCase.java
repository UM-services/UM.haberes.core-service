package um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in;

import java.time.OffsetDateTime;
import java.util.List;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento;

public interface GetCuentaMovimientosExternosUseCase {
    List<CuentaMovimiento> findAllByAsiento(OffsetDateTime fechaContable, Integer ordenContable);
    List<CuentaMovimiento> findAllEntregaDetalleByProveedorMovimientoId(Long proveedorMovimientoId);
    List<CuentaMovimiento> findAllEntregaDetalleByProveedorMovimientoIds(List<Long> proveedorMovimientoIds);
    CuentaMovimiento findByCuentaMovimientoId(Long cuentaMovimientoId);
}
