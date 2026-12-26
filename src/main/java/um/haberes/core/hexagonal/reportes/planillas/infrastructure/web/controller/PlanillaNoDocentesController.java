package um.haberes.core.hexagonal.reportes.planillas.infrastructure.web.controller;

import java.io.IOException;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.reportes.planillas.infrastructure.service.SheetService;
import um.haberes.core.util.Tool;

/**
 * Planilla No Docentes: descarga de categorías y códigos del período.
 *
 * <p>
 * Reemplaza las dos descargas del formulario legacy {@code frmPlNoDocentes}. La generación del
 * XLSX sigue en {@link SheetService}; este controlador sólo expone un contrato limpio con
 * {@code @PathVariable}.
 * </p>
 */
@RestController
@RequestMapping("/api/haberes/core/planilla-no-docentes")
@RequiredArgsConstructor
public class PlanillaNoDocentesController {

    private final SheetService service;

    @GetMapping("/categorias/{anho}/{mes}")
    public ResponseEntity<Resource> categorias(@PathVariable Integer anho, @PathVariable Integer mes)
            throws IOException {
        return Tool.generateFile(service.generateCategoriasNoDoc(anho, mes),
                "categorias-no-docentes-" + anho + "-" + String.format("%02d", mes) + ".xlsx");
    }

    @GetMapping("/codigos/{anho}/{mes}")
    public ResponseEntity<Resource> codigos(@PathVariable Integer anho, @PathVariable Integer mes)
            throws IOException {
        return Tool.generateFile(service.generateCodigosNoDoc(anho, mes),
                "codigos-no-docentes-" + anho + "-" + String.format("%02d", mes) + ".xlsx");
    }
}
