package um.haberes.core.hexagonal.liquidaciones.contratado.infrastructure.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.liquidaciones.contratado.application.service.ContratadoPersonaService;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.ContratadoPersonaDto;

@RestController
@RequestMapping("/api/haberes/core/contratadoPersona")
@RequiredArgsConstructor
public class ContratadoPersonaController {
    private final ContratadoPersonaService service;

    @GetMapping("/")
    public ResponseEntity<List<ContratadoPersonaDto>> findAll() {
        return new ResponseEntity<>(service.findAll(), HttpStatus.OK);
    }
}
