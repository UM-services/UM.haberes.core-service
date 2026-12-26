package um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.application.service.OrdenPagoService;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.OrdenPagoRequest;

@RestController
@RequestMapping("/api/haberes/core/ordenPago")
@RequiredArgsConstructor
public class OrdenPagoController {
    private final OrdenPagoService service;

    @PostMapping("/generate")
    public ResponseEntity<Boolean> generateOrdenPago(@RequestBody OrdenPagoRequest ordenPagoRequest) {
        return new ResponseEntity<>(service.generateOrdenPago(ordenPagoRequest), HttpStatus.OK);
    }
}
