package um.haberes.core.hexagonal.contabilidad.seguridad_social.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.application.exception.SeguridadSocialException;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.application.service.SeguridadSocialService;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.model.SeguridadSocial;

@RestController
@RequestMapping("/api/haberes/core/seguridadSocial")
@RequiredArgsConstructor
public class SeguridadSocialController {
    private final SeguridadSocialService service;

    @GetMapping("/unique/{anho}/{mes}")
    public ResponseEntity<SeguridadSocial> findByUnique(@PathVariable Integer anho, @PathVariable Integer mes) {
        try {
            return ResponseEntity.ok(service.findByUnique(anho, mes));
        } catch (SeguridadSocialException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping("/unique/{anho}/{mes}/opcional")
    public ResponseEntity<SeguridadSocial> findByUniqueOpcional(@PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findByUniqueOpcional(anho, mes).orElse(null), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<SeguridadSocial> add(@RequestBody SeguridadSocial seguridadSocial) {
        return ResponseEntity.ok(service.add(seguridadSocial));
    }

    @PutMapping("/{seguridadSocialId}")
    public ResponseEntity<SeguridadSocial> update(@RequestBody SeguridadSocial seguridadSocial,
            @PathVariable Long seguridadSocialId) {
        return ResponseEntity.ok(service.update(seguridadSocial, seguridadSocialId));
    }
}
