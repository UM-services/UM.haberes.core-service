package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.client;

import java.time.OffsetDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.cloud.openfeign.FeignClient;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.client.dto.AsientoSueldosExternoRequest;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.client.dto.AsientoSueldosExternoResponse;

@FeignClient(name = "tesoreria-core-service/asientoSueldos")
public interface AsientoSueldosClient {
    @PostMapping
    AsientoSueldosExternoResponse registrar(@RequestBody AsientoSueldosExternoRequest request);

    @GetMapping("/{fecha}/{orden}")
    AsientoSueldosExternoResponse consultar(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer orden);

    @DeleteMapping("/{fecha}/{orden}")
    void eliminar(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer orden);
}
