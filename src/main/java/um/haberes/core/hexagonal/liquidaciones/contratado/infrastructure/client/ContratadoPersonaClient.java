package um.haberes.core.hexagonal.liquidaciones.contratado.infrastructure.client;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.ContratadoPersonaDto;

@FeignClient(name = "tesoreria-core-service", contextId = "contratadoPersonaClient", path = "/contratadopersona")
public interface ContratadoPersonaClient {
    @GetMapping("/")
    List<ContratadoPersonaDto> findAll();
}
