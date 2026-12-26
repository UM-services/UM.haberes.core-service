package um.haberes.core.hexagonal.liquidaciones.recibo.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.CodigoGrupoView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ContribucionLegajoRecibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ContribucionLineaRecibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ControlPeriodoView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.EmpresaReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ItemDetalleReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ItemReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.LiquidacionReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.CargoLiquidacionReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ContribucionReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.EmpresaReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ItemDetalleReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ItemReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.LiquidacionReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboEventoRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboMaestrosGateway;

@ExtendWith(MockitoExtension.class)
class ReciboServiceTest {

    @Mock private ReciboRepository reciboRepository;
    @Mock private ReciboEventoRepository eventoRepository;
    @Mock private EmpresaReciboGateway empresaGateway;
    @Mock private LiquidacionReciboGateway liquidacionGateway;
    @Mock private ReciboMaestrosGateway maestrosCrossSlice;
    @Mock private ItemReciboGateway itemGateway;
    @Mock private ItemDetalleReciboGateway itemDetalleGateway;
    @Mock private ContribucionReciboGateway contribucionGateway;
    @Mock private CargoLiquidacionReciboGateway cargoLiquidacionGateway;

    @InjectMocks private ReciboService service;

    private final ItemReciboView basico = item(1, "Básico", "1000");
    private final ItemReciboView jubilacion = item(61, "Jubilación", "110");
    private final ItemReciboView total = item(96, "Total remunerativo", "1000");

    private ItemReciboView item(int codigo, String nombre, String importe) {
        return new ItemReciboView(codigo, nombre, new BigDecimal(importe));
    }

    private CodigoGrupoView grupo(int codigo, int remunerativo, int deduccion) {
        return new CodigoGrupoView(codigo, (byte) remunerativo, (byte) 0, (byte) deduccion);
    }

    @BeforeEach
    void setUp() {
        when(empresaGateway.findActual()).thenReturn(Optional.of(
                new EmpresaReciboView("Universidad de Mendoza", "30518594466",
                        "Boulogne Sur Mer 683", "Mendoza")));
        when(liquidacionGateway.porPeriodoLegajo(2026, 11, 1L, 0)).thenReturn(Optional.of(
                new LiquidacionReciboView(true, "Pérez, Ana", "20123456789",
                        new BigDecimal("12345678"),
                        OffsetDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null)));
        ControlPeriodoView control = new ControlPeriodoView(
                OffsetDateTime.of(2026, 11, 1, 0, 0, 0, 0, ZoneOffset.UTC),
                OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC),
                OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC),
                OffsetDateTime.of(2026, 11, 12, 0, 0, 0, 0, ZoneOffset.UTC));
        when(maestrosCrossSlice.controlPeriodo(2026, 11)).thenReturn(control);
        when(itemGateway.porLegajo(1L, 2026, 11)).thenReturn(List.of(basico, jubilacion, total));
        when(itemDetalleGateway.findAll(1L, 2026, 11)).thenReturn(List.of(
                new ItemDetalleReciboView(1, BigDecimal.ONE, "CARGO", new BigDecimal("1000"), null),
                new ItemDetalleReciboView(61, BigDecimal.ONE, "%", new BigDecimal("1000"),
                        new BigDecimal("11"))));
        when(maestrosCrossSlice.gruposCodigo()).thenReturn(List.of(grupo(1, 1, 0), grupo(61, 0, 1)));
        when(contribucionGateway.calcularLegajo(2026, 11, 1L)).thenReturn(Optional.of(
                new ContribucionLegajoRecibo(new BigDecimal("55.80"), List.of(
                        new ContribucionLineaRecibo("JUBPAT", "Jubilación patronal",
                                new BigDecimal("1000"), new BigDecimal("5.58"),
                                new BigDecimal("55.80"), "SEGURIDAD_SOCIAL")))));
        when(cargoLiquidacionGateway.primeraCategoriaNombre(1L, 2026, 11))
                .thenReturn(Optional.of("Profesor Titular"));
        when(reciboRepository.countByPeriodoAndTipo(2026, 11, "MENSUAL")).thenReturn(0L);
        when(reciboRepository.save(any(Recibo.class))).thenAnswer(invocation -> {
            Recibo recibo = invocation.getArgument(0);
            recibo.setReciboId(10L);
            return recibo;
        });
        when(eventoRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void emiteUnReciboConSnapshotNumeracionYHash() {
        Recibo recibo = service.emitir(1L, 2026, 11, "MENSUAL");

        assertThat(recibo.getReciboId()).isEqualTo(10L);
        assertThat(recibo.getNumero()).isEqualTo("R-202611-MENSUAL-00001");
        assertThat(recibo.getHashContenido()).hasSize(64);
        assertThat(recibo.getCodigoVerificacion()).hasSize(16);
        assertThat(recibo.getTotalRemunerativo()).isEqualByComparingTo("1000.00");
        assertThat(recibo.getTotalDeduccion()).isEqualByComparingTo("110.00");
        assertThat(recibo.getTotalNeto()).isEqualByComparingTo("890.00");
        assertThat(recibo.getTotalContribuciones()).isEqualByComparingTo("55.80");
        assertThat(recibo.getContenidoJson()).contains("REMUNERATIVO", "DEDUCCION", "CONTRIBUCION",
                "Profesor Titular");
    }
}
