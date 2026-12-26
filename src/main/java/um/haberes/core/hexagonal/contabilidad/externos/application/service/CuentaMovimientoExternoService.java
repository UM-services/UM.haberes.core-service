package um.haberes.core.hexagonal.contabilidad.externos.application.service;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetCuentaMovimientosExternosUseCase;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out.CuentaMovimientoExternoGateway;

@Service
@RequiredArgsConstructor
public class CuentaMovimientoExternoService implements GetCuentaMovimientosExternosUseCase {
    private final CuentaMovimientoExternoGateway gateway;

    @Override public List<CuentaMovimiento> findAllByAsiento(OffsetDateTime fechaContable, Integer ordenContable) {
        return gateway.findAllByAsiento(fechaContable, ordenContable);
    }
    @Override public List<CuentaMovimiento> findAllEntregaDetalleByProveedorMovimientoId(Long proveedorMovimientoId) {
        return gateway.findAllEntregaDetalleByProveedorMovimientoId(proveedorMovimientoId);
    }
    @Override public List<CuentaMovimiento> findAllEntregaDetalleByProveedorMovimientoIds(List<Long> proveedorMovimientoIds) {
        return gateway.findAllEntregaDetalleByProveedorMovimientoIds(proveedorMovimientoIds);
    }
    @Override public CuentaMovimiento findByCuentaMovimientoId(Long cuentaMovimientoId) {
        return gateway.findByCuentaMovimientoId(cuentaMovimientoId);
    }
}
