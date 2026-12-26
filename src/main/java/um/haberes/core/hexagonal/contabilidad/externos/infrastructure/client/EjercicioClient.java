package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client;

import java.time.OffsetDateTime;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.dto.EjercicioDto;

@FeignClient(name = "tesoreria-core-service/ejercicio")
public interface EjercicioClient {
    @GetMapping("/fecha/{fecha}")
    EjercicioDto findByFecha(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fecha);
}
