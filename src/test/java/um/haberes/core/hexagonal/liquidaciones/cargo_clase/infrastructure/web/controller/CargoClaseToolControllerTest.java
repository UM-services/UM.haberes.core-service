package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.web.controller;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.databind.json.JsonMapper;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClasePeriodo;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.service.CargoClaseToolService;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CargoClaseToolControllerTest {

    @Mock
    private CargoClaseToolService service;

    private CargoClaseToolController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        controller = new CargoClaseToolController(service);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private CargoClasePeriodo sampleCargoClasePeriodo() {
        CargoClasePeriodo c = new CargoClasePeriodo();
        c.setCargoClasePeriodoId(7L);
        c.setLegajoId(100L);
        c.setCargoClaseId(2L);
        c.setDependenciaId(46);
        c.setFacultadId(3);
        c.setGeograficaId(12);
        c.setPeriodoDesde(202401L);
        c.setPeriodoHasta(202406L);
        c.setHoras(20);
        c.setValorHora(new BigDecimal("45.50"));
        c.setAplicaAdicional((byte) 1);
        c.setDescripcion("Ayudante de primera");
        return c;
    }

    @Test
    void addCargo_returnsOkWithMessage() throws Exception {
        when(service.addCargo(any(CargoClasePeriodo.class))).thenReturn("Ok");

        mockMvc.perform(post("/api/haberes/core/cargoclasetool/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build().writeValueAsString(sampleCargoClasePeriodo())))
                .andExpect(status().isOk())
                .andExpect(content().string("Ok"));
    }

    @Test
    void deleteCargo_returnsOkWithMessage() throws Exception {
        when(service.deleteCargo(5L)).thenReturn("Ok");

        mockMvc.perform(delete("/api/haberes/core/cargoclasetool/{cargoClasePeriodoId}", 5))
                .andExpect(status().isOk())
                .andExpect(content().string("Ok"));
    }

    @Test
    void changeHasta_returnsOkWithMessage() throws Exception {
        when(service.changeHasta(5L, 2024, 12)).thenReturn("Ok");

        mockMvc.perform(put("/api/haberes/core/cargoclasetool/{cargoClasePeriodoId}/{anhoHasta}/{mesHasta}", 5, 2024, 12))
                .andExpect(status().isOk())
                .andExpect(content().string("Ok"));
    }

    @Test
    void updateValorHora_returnsNoContent() throws Exception {
        mockMvc.perform(get("/api/haberes/core/cargoclasetool/update/periodo/{anho}/{mes}", 2024, 6))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(service).updateValorHora(2024, 6);
    }
}
