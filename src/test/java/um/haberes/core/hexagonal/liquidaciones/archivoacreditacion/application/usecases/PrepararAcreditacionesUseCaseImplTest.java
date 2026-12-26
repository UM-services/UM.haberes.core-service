package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionBancariaGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ItemAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.LiquidacionArchivoGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.NovedadAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoBancoView;

@ExtendWith(MockitoExtension.class)
class PrepararAcreditacionesUseCaseImplTest {

    private static final Long LEGAJO_ID = 77L;

    @Mock
    private AcreditacionBancariaGateway acreditacionCrossSlice;

    @Mock
    private LiquidacionArchivoGateway liquidacionGateway;

    @Mock
    private ItemAcreditacionGateway itemGateway;

    @Mock
    private NovedadAcreditacionGateway novedadGateway;

    @InjectMocks
    private PrepararAcreditacionesUseCaseImpl prepararAcreditacionesUseCase;

    @Test
    void copiaLosCbusDelUltimoPeriodoCuandoNoHayFilas() {
        LegajoBancoView ultimo = fila(1L, 2026, 10, "0720000000000000000001", new BigDecimal("500"), null,
                (byte) 1);
        when(acreditacionCrossSlice.legajosPorPeriodo(LEGAJO_ID, 2026, 11)).thenReturn(List.of());
        when(acreditacionCrossSlice.buscarUltimoLegajo(LEGAJO_ID)).thenReturn(ultimo);
        when(acreditacionCrossSlice.legajosPorPeriodo(LEGAJO_ID, 2026, 10)).thenReturn(List.of(ultimo));
        LegajoBancoView copia = fila(2L, 2026, 11, "0720000000000000000001", new BigDecimal("500"), null,
                (byte) 1);
        when(acreditacionCrossSlice.legajosPorPeriodo(LEGAJO_ID, 2026, 11)).thenReturn(List.of(), List.of(copia));

        List<LegajoBancoView> filas = prepararAcreditacionesUseCase.verificarCbu(LEGAJO_ID, 2026, 11);

        assertThat(filas).hasSize(1);
        verify(acreditacionCrossSlice).agregarLegajo(any(LegajoBancoView.class));
    }

    @Test
    void noCopiaNadaSiElLegajoNoTieneHistorial() {
        when(acreditacionCrossSlice.legajosPorPeriodo(LEGAJO_ID, 2026, 11)).thenReturn(List.of());
        when(acreditacionCrossSlice.buscarUltimoLegajo(LEGAJO_ID)).thenReturn(null);

        assertThat(prepararAcreditacionesUseCase.verificarCbu(LEGAJO_ID, 2026, 11)).isEmpty();
        verify(acreditacionCrossSlice, never()).agregarLegajo(any(LegajoBancoView.class));
    }

    @Test
    void reparteFijoPorcentajeYResto() {
        LegajoBancoView fijo = fila(1L, 2026, 11, "0720000000000000000001", new BigDecimal("100"), null,
                (byte) 0);
        LegajoBancoView porcentaje = fila(2L, 2026, 11, "0720000000000000000002", null, new BigDecimal("50"),
                (byte) 0);
        LegajoBancoView resto = fila(3L, 2026, 11, "0720000000000000000003", null, null, (byte) 1);

        prepararAcreditacionesUseCase.calcularYGuardar(List.of(fijo, porcentaje, resto), new BigDecimal("1000.00"));

        assertThat(fijo.getAcreditado()).isEqualByComparingTo("100.00");
        assertThat(porcentaje.getAcreditado()).isEqualByComparingTo("500.00");
        assertThat(resto.getAcreditado()).isEqualByComparingTo("400.00");
        verify(acreditacionCrossSlice, times(3)).actualizarLegajo(any(LegajoBancoView.class));
    }

    @Test
    void elFijoSoloTomaLoQueQuedaDelImporte() {
        LegajoBancoView fijo = fila(1L, 2026, 11, "0720000000000000000001", new BigDecimal("1500"), null,
                (byte) 1);

        prepararAcreditacionesUseCase.calcularYGuardar(List.of(fijo), new BigDecimal("1000.00"));

        assertThat(fijo.getAcreditado()).isEqualByComparingTo("1000.00");
        verify(acreditacionCrossSlice).actualizarLegajo(eq(fijo));
    }

    private static LegajoBancoView fila(Long id, int anho, int mes, String cbu, BigDecimal fijo,
            BigDecimal porcentaje, Byte resto) {
        return new LegajoBancoView(id, LEGAJO_ID, anho, mes, cbu, fijo, porcentaje, resto, BigDecimal.ZERO, null,
                null);
    }
}
