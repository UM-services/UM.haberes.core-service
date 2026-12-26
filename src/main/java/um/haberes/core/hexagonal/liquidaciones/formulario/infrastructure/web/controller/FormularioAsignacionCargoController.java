package um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.service.FormularioAsignacionCargoService;
import um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.web.dto.FormularioAsignacionCargo;

@RestController
@RequestMapping("/api/haberes/core/formularioAsignacionCargo")
@RequiredArgsConstructor
public class FormularioAsignacionCargoController {
    private final FormularioAsignacionCargoService service;

    @GetMapping("/")
    public ResponseEntity<FormularioAsignacionCargo> findData() {
        return new ResponseEntity<>(service.findData(), HttpStatus.OK);
    }
}
