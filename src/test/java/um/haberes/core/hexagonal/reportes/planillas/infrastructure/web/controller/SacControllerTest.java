package um.haberes.core.hexagonal.reportes.planillas.infrastructure.web.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class SacControllerTest {

    @TempDir
    Path tempDir;

    @Mock
    private SheetService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SacController(service)).build();
    }

    @Test
    void simularDevuelveElXlsx() throws Exception {
        Path archivo = tempDir.resolve("simulacion.xlsx");
        Files.writeString(archivo, "xlsx");
        when(service.simulasac(2026, 2)).thenReturn(archivo.toString());

        mockMvc.perform(get("/api/haberes/core/sac/simular/{anho}/{semestre}", 2026, 2))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=simulacion-sac-2026-2.xlsx"));
    }

    @Test
    void generarDevuelve204YDelegaEnElServicio() throws Exception {
        mockMvc.perform(post("/api/haberes/core/sac/generar/{anho}/{semestre}/{adelanto}", 2026, 2, 1))
                .andExpect(status().isNoContent());

        verify(service).generasac(2026, 2, (byte) 1);
    }

    @Test
    void unSemestreInvalidoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/haberes/core/sac/generar/{anho}/{semestre}/{adelanto}", 2026, 3, 0))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unAnhoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(get("/api/haberes/core/sac/simular/{anho}/{semestre}", 1999, 1))
                .andExpect(status().isBadRequest());
    }
}
