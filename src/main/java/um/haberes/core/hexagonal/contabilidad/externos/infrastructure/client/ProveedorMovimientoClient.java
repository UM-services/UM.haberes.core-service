package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.dto.ProveedorMovimientoDto;

@FeignClient(name = "tesoreria-core-service/proveedorMovimiento")
public interface ProveedorMovimientoClient {
    @GetMapping("/ordenPago/{prefijo}/{numeroComprobante}")
    ProveedorMovimientoDto findByOrdenPago(@PathVariable Integer prefijo, @PathVariable Long numeroComprobante);
    @GetMapping("/lastOrdenPago/{prefijo}")
    ProveedorMovimientoDto findLastOrdenPago(@PathVariable Integer prefijo);
    @PostMapping("/")
    ProveedorMovimientoDto add(@RequestBody ProveedorMovimientoDto proveedorMovimiento);
}
