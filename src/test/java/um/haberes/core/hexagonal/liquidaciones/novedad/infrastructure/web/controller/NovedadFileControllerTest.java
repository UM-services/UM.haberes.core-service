package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.controller;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.databind.json.JsonMapper;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.novedad.application.exception.ImportNewsException;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.exception.PlanillaInvalidaException;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.exception.TituloNotFoundException;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.service.NovedadFileService;
import um.haberes.core.util.transfer.ErrorPlanilla;
import um.haberes.core.util.transfer.FileInfo;
import um.haberes.core.util.transfer.NovedadesTransferencia;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class NovedadFileControllerTest {

    @Mock
    private NovedadFileService service;

    @InjectMocks
    private NovedadFileController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void upload_returnsOkWithServiceResponse() throws Exception {
        FileInfo fileInfo = new FileInfo("novedades.xlsx", "YWJjZGVm");
        when(service.upload(fileInfo, 2024, 6, true)).thenReturn("Upload ok");

        mockMvc.perform(post("/api/haberes/core/novedadfile/upload/{anho}/{mes}/{stepByStep}", 2024, 6, true)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build().writeValueAsString(fileInfo)))
                .andExpect(status().isOk())
                .andExpect(content().string("Upload ok"));
    }

    @Test
    void upload_whenTituloNotFound_returnsBadRequest() throws Exception {
        when(service.upload(any(FileInfo.class), anyInt(), anyInt(), anyBoolean()))
                .thenThrow(new TituloNotFoundException("titulo no encontrado"));

        mockMvc.perform(post("/api/haberes/core/novedadfile/upload/{anho}/{mes}/{stepByStep}", 2024, 6, false)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build().writeValueAsString(new FileInfo("novedades.xlsx", "YWJjZGVm"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void upload_whenPlanillaInvalida_returnsUnprocessableEntityConDetalle() throws Exception {
        ErrorPlanilla error = new ErrorPlanilla("87 OSDE", 9, "importe", 2973L, 87, "importe vacío");
        when(service.upload(any(FileInfo.class), anyInt(), anyInt(), anyBoolean()))
                .thenThrow(new PlanillaInvalidaException(List.of(error)));

        mockMvc.perform(post("/api/haberes/core/novedadfile/upload/{anho}/{mes}/{stepByStep}", 2026, 11, false)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build()
                                .writeValueAsString(new FileInfo("novedades.xlsx", "YWJjZGVm"))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalErrores").value(1))
                .andExpect(jsonPath("$.message").value("La planilla tiene 1 error bloqueante; no se cargó ninguna novedad."))
                .andExpect(jsonPath("$.errores[0].hoja").value("87 OSDE"))
                .andExpect(jsonPath("$.errores[0].fila").value(9))
                .andExpect(jsonPath("$.errores[0].columna").value("importe"))
                .andExpect(jsonPath("$.errores[0].legajoId").value(2973))
                .andExpect(jsonPath("$.errores[0].codigoId").value(87))
                .andExpect(jsonPath("$.errores[0].motivo").value("importe vacío"));
    }

    @Test
    void importNews_returnsNoContent() throws Exception {
        mockMvc.perform(get("/api/haberes/core/novedadfile/import/{anho}/{mes}", 2024, 6))
                .andExpect(status().isNoContent());
    }

    @Test
    void importNews_whenImportNewsException_propagatesUnhandled() throws Exception {
        doThrow(new ImportNewsException(100L, 2024, 6, 5, 1)).when(service).importNews(2024, 6);

        Exception thrown = assertThrows(Exception.class, () -> mockMvc.perform(
                get("/api/haberes/core/novedadfile/import/{anho}/{mes}", 2024, 6)));
        boolean found = false;
        for (Throwable t = thrown; t != null && !found; t = t.getCause()) {
            found = t instanceof ImportNewsException;
        }
        assertTrue(found, "ImportNewsException should propagate because service call is outside the try block");
    }

    @Test
    void transfer_returnsCounts() throws Exception {
        when(service.transfer(2024, 6)).thenReturn(new NovedadesTransferencia(3, 4, 2, 9));

        mockMvc.perform(post("/api/haberes/core/novedadfile/transfer/{anho}/{mes}", 2024, 6))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nuevas").value(3))
                .andExpect(jsonPath("$.actualizadas").value(4))
                .andExpect(jsonPath("$.sinCambios").value(2))
                .andExpect(jsonPath("$.total").value(9));
    }

    @Test
    void transferLegacy_returnsNoContent() throws Exception {
        when(service.transfer(2024, 6)).thenReturn(new NovedadesTransferencia(1, 0, 0, 1));

        mockMvc.perform(get("/api/haberes/core/novedadfile/transfer/{anho}/{mes}", 2024, 6))
                .andExpect(status().isNoContent());
    }
}
