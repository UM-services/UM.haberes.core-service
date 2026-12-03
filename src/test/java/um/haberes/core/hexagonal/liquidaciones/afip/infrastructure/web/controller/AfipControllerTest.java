package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.web.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import um.haberes.core.hexagonal.liquidaciones.afip.application.exception.AfipException;
import um.haberes.core.hexagonal.liquidaciones.afip.application.service.AfipService;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ArchivoAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.VarianteAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.layout.SicoreLayout;
import um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.web.mapper.AfipDtoMapper;

@ExtendWith(MockitoExtension.class)
class AfipControllerTest {

    private static final Integer ANHO = 2026;
    private static final Integer MES = 9;
    private static final byte[] CONTENIDO = "linea de prueba".getBytes(SicoreLayout.CHARSET_ANSI);

    @Mock
    private AfipService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AfipController controller = new AfipController(service, new AfipDtoMapper());
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void generarDevuelveElArchivoEnBase64() throws Exception {
        when(service.generar(ANHO, MES, VarianteAfip.SICORE)).thenReturn(archivo());

        mockMvc.perform(get("/api/haberes/core/afip/{variante}/{anho}/{mes}", "sicore", ANHO, MES))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreArchivo").value("sicore-2026-09.txt"))
                .andExpect(jsonPath("$.variante").value("SICORE"))
                .andExpect(jsonPath("$.contenido").value(Base64.getEncoder().encodeToString(CONTENIDO)))
                .andExpect(jsonPath("$.cantidadRegistros").value(1))
                .andExpect(jsonPath("$.omitidos").isEmpty())
                .andExpect(jsonPath("$.advertencias").isEmpty());
    }

    @Test
    void aceptaLaVarianteRegistralNoDocente() throws Exception {
        when(service.generar(ANHO, MES, VarianteAfip.REGISTRAL_NO_DOCENTE))
                .thenReturn(ArchivoAfip.builder()
                        .variante(VarianteAfip.REGISTRAL_NO_DOCENTE)
                        .nombreArchivo("registral-no-docente-2026-09.txt")
                        .contenido(CONTENIDO)
                        .cantidad(1)
                        .build());

        mockMvc.perform(get("/api/haberes/core/afip/{variante}/{anho}/{mes}", "registral-no-docente", ANHO, MES))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variante").value("REGISTRAL_NO_DOCENTE"));
    }

    @Test
    void unaVarianteInvalidaDevuelve400() throws Exception {
        mockMvc.perform(get("/api/haberes/core/afip/{variante}/{anho}/{mes}", "otra", ANHO, MES))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unErrorDeNegocioDevuelve422() throws Exception {
        when(service.generar(ANHO, MES, VarianteAfip.SICORE))
                .thenThrow(new AfipException("No se pudo generar el archivo"));

        mockMvc.perform(get("/api/haberes/core/afip/{variante}/{anho}/{mes}", "sicore", ANHO, MES))
                .andExpect(status().isUnprocessableEntity());
    }

    private ArchivoAfip archivo() {
        return ArchivoAfip.builder()
                .variante(VarianteAfip.SICORE)
                .nombreArchivo("sicore-2026-09.txt")
                .contenido(CONTENIDO)
                .cantidad(1)
                .build();
    }
}
