package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ControlAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ControlAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EstadoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ItemAcreditacionView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LiquidacionAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ValidadorAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ArchivoAcreditacionJobRepository;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ItemAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.LiquidacionArchivoGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.NovedadAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.PersonaAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.PersonaAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionBancariaGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ExcluidoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoBancoView;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConsultarControlAcreditacionUseCaseImplTest {

    private static final LocalDate FECHA_PAGO = LocalDate.of(2026, 12, 18);

    @Mock
    private ItemAcreditacionGateway itemGateway;

    @Mock
    private LiquidacionArchivoGateway liquidacionGateway;

    @Mock
    private NovedadAcreditacionGateway novedadGateway;

    @Mock
    private PersonaAcreditacionGateway personaAcreditacionGateway;

    @Mock
    private AcreditacionBancariaGateway acreditacionCrossSlice;

    @Mock
    private ArchivoAcreditacionJobRepository jobRepository;

    @InjectMocks
    private ConsultarControlAcreditacionUseCaseImpl useCase;

    @Test
    void detectaElLegajoSinCbuYComparaContraElTotalGeneral() {
        stubUniverso(List.of(item(1L, "1000.00"), item(6191L, "440285.00")),
                List.of(liquidacion(1L), liquidacion(6191L)),
                List.of(persona(1L, "20123456789"), persona(6191L, "20405955041")));
        when(acreditacionCrossSlice.legajosPorLegajoIdsYPeriodo(anyList(), anyInt(), anyInt()))
                .thenReturn(List.of(fila(1L, 10L, "0720000000000000000001", "0", "0", (byte) 1)));
        when(acreditacionCrossSlice.historialBasicoPorLegajos(anyList()))
                .thenReturn(List.of());
        stubJobs(List.of(job(1, new BigDecimal("1000.00"), EstadoArchivoAcreditacionJob.COMPLETADO,
                LocalDateTime.of(2026, 12, 18, 16, 0))), List.of());

        ControlAcreditacion control = useCase.consultar(filtro());

        assertThat(control.getTotalGeneral().getLegajos()).isEqualTo(2);
        assertThat(control.getTotalGeneral().getImporte()).isEqualByComparingTo("441285.00");
        assertThat(control.getCobertura().isCompleta()).isFalse();
        assertThat(control.getCobertura().getDiferenciaLegajos()).isEqualTo(1);
        assertThat(control.getCobertura().getDiferenciaImporte()).isEqualByComparingTo("440285.00");
        assertThat(control.getFaltantes()).hasSize(1);
        assertThat(control.getFaltantes().get(0).getLegajoId()).isEqualTo(6191L);
        assertThat(control.getFaltantes().get(0).getMotivo()).isEqualTo(ValidadorAcreditacion.MOTIVO_SIN_CBU);
        assertThat(control.getFaltantes().get(0).getImporteNeto()).isEqualByComparingTo("440285.00");
        ControlAcreditacion.Banco santander = control.getBancos().stream()
                .filter(b -> b.getBanco().equals("santander")).findFirst().orElseThrow();
        assertThat(santander.getEsperado().getLegajos()).isEqualTo(1);
        assertThat(santander.getEsperado().getImporte()).isEqualByComparingTo("1000.00");
        assertThat(santander.getGenerado().getJobId()).isEqualTo("job-1");
        assertThat(santander.getDiferencia().getImporte()).isEqualByComparingTo("0.00");
    }

    @Test
    void simulaLaCopiaDelUltimoPeriodoSinEscribirEnBase() {
        stubUniverso(List.of(item(77L, "1000.00")), List.of(liquidacion(77L)),
                List.of(persona(77L, "20123456789")));
        when(acreditacionCrossSlice.legajosPorLegajoIdsYPeriodo(anyList(), anyInt(), anyInt()))
                .thenReturn(List.of());
        LegajoBancoView anterior = fila(77L, 20L, "0720000000000000000009", "0", "0", (byte) 1);
        anterior.setAnho(2026);
        anterior.setMes(11);
        when(acreditacionCrossSlice.historialBasicoPorLegajos(anyList())).thenReturn(List.of(anterior));
        stubJobs(List.of(), List.of());

        ControlAcreditacion control = useCase.consultar(filtro());

        assertThat(control.getFaltantes()).isEmpty();
        assertThat(control.getBancos().stream()
                .filter(b -> b.getBanco().equals("santander")).findFirst().orElseThrow()
                .getEsperado().getImporte()).isEqualByComparingTo("1000.00");
        verify(acreditacionCrossSlice, never()).agregarLegajo(any(LegajoBancoView.class));
        verify(acreditacionCrossSlice, never()).actualizarLegajo(any(LegajoBancoView.class));
    }

    @Test
    void reparteElImporteEntreSantanderYOrosBancos() {
        stubUniverso(List.of(item(746L, "1000.00")), List.of(liquidacion(746L)),
                List.of(persona(746L, "27235470751")));
        List<LegajoBancoView> filas = List.of(
                fila(746L, 1L, "2850408140096201399498", "0", "30", (byte) 0),
                fila(746L, 2L, "0720068788000015448572", "0", "0", (byte) 1));
        when(acreditacionCrossSlice.legajosPorLegajoIdsYPeriodo(anyList(), anyInt(), anyInt()))
                .thenReturn(filas);
        stubJobs(List.of(), List.of());

        ControlAcreditacion control = useCase.consultar(filtro());

        assertThat(control.getFaltantes()).isEmpty();
        ControlAcreditacion.Banco santander = control.getBancos().stream()
                .filter(b -> b.getBanco().equals("santander")).findFirst().orElseThrow();
        ControlAcreditacion.Banco otros = control.getBancos().stream()
                .filter(b -> b.getBanco().equals("otrosbancos")).findFirst().orElseThrow();
        assertThat(santander.getEsperado().getImporte()).isEqualByComparingTo("700.00");
        assertThat(otros.getEsperado().getImporte()).isEqualByComparingTo("300.00");
    }

    @Test
    void elExcluidoNoSeCuentaComoFaltanteNiGeneraDiferencia() {
        stubUniverso(List.of(item(2L, "500.00")), List.of(liquidacion(2L)),
                List.of(persona(2L, "27222222222")));
        when(acreditacionCrossSlice.excluidosPorPeriodo(2026, 12))
                .thenReturn(List.of(new ExcluidoView(2L)));
        when(acreditacionCrossSlice.legajosPorLegajoIdsYPeriodo(anyList(), anyInt(), anyInt()))
                .thenReturn(List.of());
        stubJobs(List.of(), List.of());

        ControlAcreditacion control = useCase.consultar(filtro());

        assertThat(control.getTotalExcluidos().getLegajos()).isEqualTo(1);
        assertThat(control.getTotalExcluidos().getImporte()).isEqualByComparingTo("500.00");
        assertThat(control.getCobertura().isCompleta()).isTrue();
        assertThat(control.getCobertura().getDiferenciaImporte()).isEqualByComparingTo("0.00");
        assertThat(control.getFaltantes()).hasSize(1);
        assertThat(control.getFaltantes().get(0).getMotivo()).isEqualTo(ValidadorAcreditacion.MOTIVO_EXCLUIDO);
    }

    @Test
    void detectaArchivoGeneradoConMenosLegajosQueLosEsperados() {
        stubUniverso(List.of(item(1L, "1000.00"), item(2L, "1000.00")),
                List.of(liquidacion(1L), liquidacion(2L)),
                List.of(persona(1L, "20123456789"), persona(2L, "27222222222")));
        when(acreditacionCrossSlice.legajosPorLegajoIdsYPeriodo(anyList(), anyInt(), anyInt()))
                .thenReturn(List.of(
                        fila(1L, 10L, "0720000000000000000001", "0", "0", (byte) 1),
                        fila(2L, 11L, "0720000000000000000002", "0", "0", (byte) 1)));
        stubJobs(List.of(job(1, new BigDecimal("1000.00"), EstadoArchivoAcreditacionJob.COMPLETADO,
                LocalDateTime.of(2026, 12, 18, 16, 0))), List.of());

        ControlAcreditacion control = useCase.consultar(filtro());

        assertThat(control.getFaltantes()).isEmpty();
        assertThat(control.getCobertura().isCompleta()).isFalse();
        assertThat(control.getCobertura().getDiferenciaLegajos()).isEqualTo(1);
        assertThat(control.getCobertura().getDiferenciaImporte()).isEqualByComparingTo("1000.00");
        ControlAcreditacion.Banco santander = control.getBancos().stream()
                .filter(b -> b.getBanco().equals("santander")).findFirst().orElseThrow();
        assertThat(santander.getDiferencia().getLegajos()).isEqualTo(1);
        assertThat(santander.getDiferencia().getImporte()).isEqualByComparingTo("1000.00");
    }

    private ControlAcreditacionFiltro filtro() {
        return ControlAcreditacionFiltro.builder()
                .anho(2026)
                .mes(12)
                .fechaPago(FECHA_PAGO)
                .salida("T")
                .dependenciaId(0)
                .codigoId(0)
                .cci(true)
                .build();
    }

    private void stubUniverso(List<ItemAcreditacionView> items, List<LiquidacionAcreditacion> liquidaciones,
            List<PersonaAcreditacion> personas) {
        when(itemGateway.netoPositivo(anyInt(), anyInt())).thenReturn(items);
        when(liquidacionGateway.porPeriodo(anyInt(), anyInt())).thenReturn(liquidaciones);
        when(personaAcreditacionGateway.porLegajos(anyList())).thenReturn(personas);
        when(acreditacionCrossSlice.excluidosPorPeriodo(anyInt(), anyInt())).thenReturn(List.of());
    }

    private void stubJobs(List<ArchivoAcreditacionJob> santander, List<ArchivoAcreditacionJob> otros) {
        when(jobRepository.findAllByPeriodo(anyInt(), anyInt(), any(BancoArchivoAcreditacion.class)))
                .thenAnswer(invocation -> {
                    BancoArchivoAcreditacion banco = invocation.getArgument(2);
                    return banco == BancoArchivoAcreditacion.SANTANDER ? santander : otros;
                });
    }

    private ItemAcreditacionView item(Long legajoId, String importe) {
        return new ItemAcreditacionView(legajoId, 99, new BigDecimal(importe));
    }

    private LiquidacionAcreditacion liquidacion(Long legajoId) {
        return LiquidacionAcreditacion.builder()
                .legajoId(legajoId)
                .anho(2026)
                .mes(12)
                .dependenciaId(90)
                .salida("T")
                .build();
    }

    private PersonaAcreditacion persona(Long legajoId, String cuil) {
        return new PersonaAcreditacion(legajoId, new BigDecimal("40595504"), "APELLIDO", "NOMBRE",
                cuil, 90, "T");
    }

    private LegajoBancoView fila(Long legajoId, Long id, String cbu, String fijo, String porcentaje,
            byte resto) {
        LegajoBancoView fila = new LegajoBancoView();
        fila.setLegajoBancoId(id);
        fila.setLegajoId(legajoId);
        fila.setAnho(2026);
        fila.setMes(12);
        fila.setCbu(cbu);
        fila.setFijo(new BigDecimal(fijo));
        fila.setPorcentaje(new BigDecimal(porcentaje));
        fila.setResto(resto);
        fila.setAcreditado(BigDecimal.ZERO);
        return fila;
    }

    private ArchivoAcreditacionJob job(int cantidad, BigDecimal total, EstadoArchivoAcreditacionJob estado,
            LocalDateTime finalizado) {
        return ArchivoAcreditacionJob.builder()
                .jobId("job-" + cantidad)
                .banco(BancoArchivoAcreditacion.SANTANDER)
                .estado(estado)
                .anho(2026)
                .mes(12)
                .fechaPago(FECHA_PAGO)
                .salida("T")
                .dependenciaId(0)
                .codigoId(0)
                .completo(true)
                .cantidad(cantidad)
                .total(total)
                .finalizado(finalizado)
                .build();
    }
}
