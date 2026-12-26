package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento;

@FeignClient(name = "tesoreria-core-service/cuentaMovimiento")
public interface CuentaMovimientoClient {
    @GetMapping("/asiento/{fechaContable}/{ordenContable}")
    List<CuentaMovimiento> findAllByAsiento(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fechaContable,
            @PathVariable Integer ordenContable);

    @GetMapping("/entregaDetalle/{proveedorMovimientoId}")
    List<CuentaMovimiento> findAllEntregaDetalleByProveedorMovimientoId(@PathVariable Long proveedorMovimientoId);

    @PostMapping("/entregaDetalle")
    List<CuentaMovimiento> findAllEntregaDetalleByProveedorMovimientoIds(@RequestBody List<Long> proveedorMovimientoIds);

    @GetMapping("/{cuentaMovimientoId}")
    CuentaMovimiento findByCuentaMovimientoId(@PathVariable Long cuentaMovimientoId);
}
