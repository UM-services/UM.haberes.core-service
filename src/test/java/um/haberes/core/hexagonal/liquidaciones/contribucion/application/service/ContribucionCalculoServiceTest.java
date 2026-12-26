package um.haberes.core.hexagonal.liquidaciones.contribucion.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.contribucion.application.config.ContribucionProperties;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ConciliacionContribuciones;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.LiquidacionContribucionDatos;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.RubroContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.TipoContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ContribucionCalculoGateway;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.LiquidacionContribucionGateway;

@ExtendWith(MockitoExtension.class)
class ContribucionCalculoServiceTest {

    @Mock
    private LiquidacionContribucionGateway liquidacionGateway;
    @Mock
    private ContribucionCalculoGateway calculoGateway;
    @Mock
    private ControlContribucionService controlContribucionService;
    @Mock
    private ContribucionProperties properties;

    @InjectMocks
    private ContribucionCalculoService service;

    private final LiquidacionContribucionDatos liquidacion = new LiquidacionContribucionDatos(
            1L, 2026, 11, true, 1L, "20123456789", "Pérez", "Ana", "Pérez, Ana",
            1, 0, 0, null, null, null, null);

    @BeforeEach
    void setUp() {
        when(calculoGateway.existeControl(2026, 11)).thenReturn(true);
        when(controlContribucionService.findAll(2026, 11)).thenReturn(List.of(
                concepto("JUBPAT", "Jubilación patronal", 1, "10", "0",
                        RubroContribucion.SEGURIDAD_SOCIAL),
                concepto("ART", "ART", 9, "2", "0", RubroContribucion.ART),
                concepto("SCVO", "Seguro de vida", null, "0", "100", RubroContribucion.OTRO)));
        when(liquidacionGateway.porPeriodo(2026, 11))
                .thenReturn(List.of(liquidacion));
        var contexto = new ContribucionCalculoGateway.AfipContexto("20123456789",
                new BigDecimal("1000"), null, null, null, new BigDecimal("1000"), null);
        when(calculoGateway.contextos(eq(2026), eq(11), anyList())).thenReturn(List.of(contexto));
    }

    private ControlContribucion concepto(String codigo, String nombre, Integer base,
            String tasa, String fijo, RubroContribucion rubro) {
        return ControlContribucion.builder()
                .codigo(codigo)
                .nombre(nombre)
                .baseAfip(base)
                .tasa(new BigDecimal(tasa))
                .importeFijo(new BigDecimal(fijo))
                .tipo(TipoContribucion.LEGAL)
                .rubro(rubro)
                .activo((byte) 1)
                .build();
    }

    @Test
    void calculaTasasEImportesFijosPorLegajo() {
        var legajos = service.calcular(2026, 11, List.of());

        assertThat(legajos).hasSize(1);
        assertThat(legajos.get(0).total()).isEqualByComparingTo("220.00");
        assertThat(legajos.get(0).lineas()).extracting("codigo")
                .containsExactly("JUBPAT", "ART", "SCVO");
        assertThat(legajos.get(0).lineas().get(0).importe()).isEqualByComparingTo("100.00");
        assertThat(legajos.get(0).lineas().get(2).importe()).isEqualByComparingTo("100.00");
    }

    @Test
    void conciliaContraElTotalDelF931() {
        when(properties.getConciliacionTolerancia()).thenReturn(new BigDecimal("1.00"));
        when(calculoGateway.totalF931(2026, 11)).thenReturn(new BigDecimal("220.00"));

        ConciliacionContribuciones resultado = service.conciliar(2026, 11, List.of());

        assertThat(resultado.totalCalculado()).isEqualByComparingTo("220.00");
        assertThat(resultado.totalF931()).isEqualByComparingTo("220.00");
        assertThat(resultado.diferencia()).isEqualByComparingTo("0.00");
        assertThat(resultado.estado()).isEqualTo("OK");
    }

    @Test
    void marcaDiferenciaCuandoNoCoincide() {
        when(properties.getConciliacionTolerancia()).thenReturn(new BigDecimal("1.00"));
        when(calculoGateway.totalF931(2026, 11)).thenReturn(new BigDecimal("100.00"));

        ConciliacionContribuciones resultado = service.conciliar(2026, 11, List.of());

        assertThat(resultado.diferencia()).isEqualByComparingTo("120.00");
        assertThat(resultado.estado()).isEqualTo("DIFERENCIA");
    }

    @Test
    void marcaSinF931CuandoNoHayDeclaracion() {
        when(properties.getConciliacionTolerancia()).thenReturn(new BigDecimal("1.00"));

        ConciliacionContribuciones resultado = service.conciliar(2026, 11, List.of());

        assertThat(resultado.totalF931()).isNull();
        assertThat(resultado.diferencia()).isNull();
        assertThat(resultado.estado()).isEqualTo("SIN_F931");
    }
}
