package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.afip.application.exception.AfipException;
import um.haberes.core.hexagonal.liquidaciones.afip.application.service.AfipService;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.VarianteAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.web.dto.AfipResponse;
import um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.web.mapper.AfipDtoMapper;

@RestController
@RequestMapping("/api/haberes/core/afip")
@RequiredArgsConstructor
public class AfipController {

    private final AfipService service;
    private final AfipDtoMapper mapper;

    @GetMapping("/{variante}/{anho}/{mes}")
    public ResponseEntity<AfipResponse> generar(@PathVariable String variante, @PathVariable Integer anho,
            @PathVariable Integer mes) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.generar(anho, mes, VarianteAfip.from(variante))));
        } catch (AfipException e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
