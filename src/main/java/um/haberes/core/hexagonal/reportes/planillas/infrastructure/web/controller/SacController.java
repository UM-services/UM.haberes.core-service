package um.haberes.core.hexagonal.reportes.planillas.infrastructure.web.controller;

import java.io.IOException;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.reportes.planillas.infrastructure.service.SheetService;
import um.haberes.core.util.Tool;

/**
 * Generar SAC: simulación XLSX y generación de la liquidación del semestre.
 *
 * <p>
 * Reemplaza el formulario legacy {@code frmGeneraSAC}. La simulación es de sólo lectura; la
 * generación escribe las liquidaciones del SAC y se expone con {@code POST} para no usar un
 * {@code GET} con efectos secundarios.
 * </p>
 */
@RestController
@RequestMapping("/api/haberes/core/sac")
@RequiredArgsConstructor
public class SacController {

    private final SheetService service;

    @GetMapping("/simular/{anho}/{semestre}")
    public ResponseEntity<Resource> simular(@PathVariable Integer anho, @PathVariable Integer semestre)
            throws IOException {
        validarPeriodo(anho, semestre);
        return Tool.generateFile(service.simulasac(anho, semestre),
                "simulacion-sac-" + anho + "-" + semestre + ".xlsx");
    }

    @PostMapping("/generar/{anho}/{semestre}/{adelanto}")
    public ResponseEntity<Void> generar(@PathVariable Integer anho, @PathVariable Integer semestre,
            @PathVariable Byte adelanto) {
        validarPeriodo(anho, semestre);
        if (adelanto == null || (adelanto != 0 && adelanto != 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El indicador de adelanto debe ser 0 o 1");
        }
        service.generasac(anho, semestre, adelanto);
        return ResponseEntity.noContent().build();
    }

    private void validarPeriodo(Integer anho, Integer semestre) {
        if (anho == null || anho < 2000 || anho > 2100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El año debe estar entre 2000 y 2100");
        }
        if (semestre == null || (semestre != 1 && semestre != 2)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El semestre debe ser 1 o 2");
        }
    }
}
