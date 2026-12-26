package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.dto.CuentaDto;

@FeignClient(name = "tesoreria-core-service/cuenta")
public interface CuentaClient {
    @GetMapping("/")
    List<CuentaDto> findAll();
    @PostMapping("/search/{visible}")
    List<CuentaDto> findByStrings(@RequestBody List<String> conditions, @PathVariable Boolean visible);
    @GetMapping("/{numeroCuenta}")
    CuentaDto findByNumeroCuenta(@PathVariable BigDecimal numeroCuenta);
    @GetMapping("/id/{cuentaContableId}")
    CuentaDto findByCuentaContableId(@PathVariable Long cuentaContableId);
}
