package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.adapter;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out.CuentaMovimientoExternoGateway;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.CuentaMovimientoClient;

@Component
@RequiredArgsConstructor
public class CuentaMovimientoExternoGatewayAdapter implements CuentaMovimientoExternoGateway {
    private final CuentaMovimientoClient client;

    @Override public List<CuentaMovimiento> findAllByAsiento(OffsetDateTime fechaContable, Integer ordenContable) {
        return client.findAllByAsiento(fechaContable, ordenContable);
    }
    @Override public List<CuentaMovimiento> findAllEntregaDetalleByProveedorMovimientoId(Long proveedorMovimientoId) {
        return client.findAllEntregaDetalleByProveedorMovimientoId(proveedorMovimientoId);
    }
    @Override public List<CuentaMovimiento> findAllEntregaDetalleByProveedorMovimientoIds(List<Long> proveedorMovimientoIds) {
        return client.findAllEntregaDetalleByProveedorMovimientoIds(proveedorMovimientoIds);
    }
    @Override public CuentaMovimiento findByCuentaMovimientoId(Long cuentaMovimientoId) {
        return client.findByCuentaMovimientoId(cuentaMovimientoId);
    }
}
