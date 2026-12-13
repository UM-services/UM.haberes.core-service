package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.controller;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.databind.json.JsonMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.AsientoSueldosJobService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPeriodo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPropuesta;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosResultado;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AcreditacionPeriodo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EstadoAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EtapaAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.InicioAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalesSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.GenerarAsientoSueldosUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.GetAsientoSueldosPeriodoUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.LimpiarAsientoSueldosUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.ProponerAsientoSueldosUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.mapper.AsientoSueldosDtoMapper;

@ExtendWith(MockitoExtension.class)
class AsientoSueldosControllerTest {

    private static final BigDecimal CUENTA = new BigDecimal("20101010002");

    @Mock ProponerAsientoSueldosUseCase proponer;
    @Mock GenerarAsientoSueldosUseCase generar;
    @Mock LimpiarAsientoSueldosUseCase limpiar;
    @Mock GetAsientoSueldosPeriodoUseCase periodo;
    @Mock AsientoSueldosJobService jobs;
    @Spy AsientoSueldosDtoMapper mapper = new AsientoSueldosDtoMapper();

    @InjectMocks
    AsientoSueldosController controller;

    private MockMvc mockMvc;
    private final JsonMapper objectMapper = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new org.springframework.http.converter.json.JacksonJsonHttpMessageConverter(
                        objectMapper))
                .build();
    }

    private List<AsientoSueldosLinea> lineas() {
        return List.of(new AsientoSueldosLinea(CUENTA, "Sueldos a pagar", (byte) 0,
                new BigDecimal("700"), "Sueldos 11/2026", false, new BigDecimal("700")));
    }

    @Test
    void devuelveElPeriodo() throws Exception {
        when(periodo.getPeriodo(2026, 11)).thenReturn(new AsientoSueldosPeriodo(2026, 11,
                new AcreditacionPeriodo(1L, LocalDate.of(2026, 11, 30), 140, BigDecimal.ZERO,
                        BigDecimal.ZERO, BigDecimal.ZERO),
                new TotalesSueldos(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.valueOf(700),
                        BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                null, null, List.of()));

        mockMvc.perform(get("/api/haberes/core/contable/asientoSueldos/periodo/2026/11"))
                .andExpect(status().isOk());
    }

    @Test
    void previsualizaLaPropuesta() throws Exception {
        when(proponer.proponer(any(), any(), any(), any())).thenReturn(new AsientoSueldosPropuesta(2026, 11,
                "Sueldos 11/2026", lineas(), BigDecimal.ZERO, BigDecimal.ZERO, true,
                BigDecimal.ZERO, BigDecimal.ZERO, List.of()));

        mockMvc.perform(post("/api/haberes/core/contable/asientoSueldos/preview")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"anho\":2026,\"mes\":11}"))
                .andExpect(status().isOk());
    }

    @Test
    void generaElAsiento() throws Exception {
        when(generar.generar(any())).thenReturn(new AsientoSueldosResultado(2026, 11,
                LocalDate.of(2026, 11, 30), 140, "Asiento de Sueldos 11/2026", lineas(),
                BigDecimal.ZERO, BigDecimal.ZERO, true, List.of()));

        mockMvc.perform(post("/api/haberes/core/contable/asientoSueldos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"anho\":2026,\"mes\":11,\"lineas\":[]}"))
                .andExpect(status().isOk());
    }

    @Test
    void borraElAsientoYLasImputaciones() throws Exception {
        mockMvc.perform(delete("/api/haberes/core/contable/asientoSueldos/2026/11"))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/haberes/core/contable/asientoSueldos/imputaciones/2026/11"))
                .andExpect(status().isNoContent());
    }

    @Test
    void creaElJobIndividual() throws Exception {
        AsientoSueldosJob job = AsientoSueldosJob.builder().jobId("j1").estado(EstadoAsientoSueldosJob.PENDIENTE)
                .etapa(EtapaAsientoSueldosJob.ENCOLADO).anho(2026).mes(11).build();
        when(jobs.crear(any(), any(), any(), any())).thenReturn(InicioAsientoSueldosJob.iniciado(job));

        mockMvc.perform(post("/api/haberes/core/contable/asientoSueldos/individuales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"anho\":2026,\"mes\":11}"))
                .andExpect(status().isAccepted());
    }

    @Test
    void avisaSiElJobYaEstaEnCurso() throws Exception {
        AsientoSueldosJob job = AsientoSueldosJob.builder().jobId("j1").estado(EstadoAsientoSueldosJob.EN_PROCESO)
                .anho(2026).mes(11).build();
        when(jobs.crear(any(), any(), any(), any()))
                .thenReturn(InicioAsientoSueldosJob.noIniciado("JOB_EN_CURSO", job));

        mockMvc.perform(post("/api/haberes/core/contable/asientoSueldos/individuales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"anho\":2026,\"mes\":11}"))
                .andExpect(status().isConflict())
                .andExpect(header().string("X-Job-Motivo", "JOB_EN_CURSO"));
    }

    @Test
    void devuelveElJob() throws Exception {
        when(jobs.findById("j1")).thenReturn(java.util.Optional.of(AsientoSueldosJob.builder().jobId("j1")
                .estado(EstadoAsientoSueldosJob.COMPLETADO).anho(2026).mes(11).build()));
        when(jobs.errores("j1")).thenReturn(List.of());

        mockMvc.perform(get("/api/haberes/core/contable/asientoSueldos/individuales/jobs/j1"))
                .andExpect(status().isOk());
    }
}
