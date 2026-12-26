package um.haberes.core.hexagonal.reportes.planillas.infrastructure.web.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import um.haberes.core.hexagonal.reportes.planillas.infrastructure.service.SheetService;

@ExtendWith(MockitoExtension.class)
class PlanillaNoDocentesControllerTest {

    @TempDir
    Path tempDir;

    @Mock
    private SheetService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PlanillaNoDocentesController(service)).build();
    }

    @Test
    void descargaCategorias() throws Exception {
        Path archivo = tempDir.resolve("categorias.xlsx");
        Files.writeString(archivo, "xlsx");
        when(service.generateCategoriasNoDoc(2026, 9)).thenReturn(archivo.toString());

        mockMvc.perform(get("/api/haberes/core/planilla-no-docentes/categorias/{anho}/{mes}", 2026, 9))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=categorias-no-docentes-2026-09.xlsx"));
    }

    @Test
    void descargaCodigos() throws Exception {
        Path archivo = tempDir.resolve("codigos.xlsx");
        Files.writeString(archivo, "xlsx");
        when(service.generateCodigosNoDoc(2026, 9)).thenReturn(archivo.toString());

        mockMvc.perform(get("/api/haberes/core/planilla-no-docentes/codigos/{anho}/{mes}", 2026, 9))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=codigos-no-docentes-2026-09.xlsx"));
    }
}
