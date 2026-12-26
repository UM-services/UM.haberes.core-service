package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.ConsultarControlAcreditacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.ControlAcreditacionRequest;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.ControlAcreditacionResponse;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.mapper.ControlAcreditacionDtoMapper;

@RestController
@RequestMapping("/api/haberes/core/acreditacion/archivo/control")
@RequiredArgsConstructor
public class ControlAcreditacionController {

    private final ConsultarControlAcreditacionUseCase controlUseCase;
    private final ControlAcreditacionDtoMapper dtoMapper;

    @PostMapping({"", "/"})
    public ResponseEntity<ControlAcreditacionResponse> consultar(@Valid @RequestBody ControlAcreditacionRequest request) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(controlUseCase.consultar(dtoMapper.toDomain(request))));
        } catch (ArchivoAcreditacionException e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
