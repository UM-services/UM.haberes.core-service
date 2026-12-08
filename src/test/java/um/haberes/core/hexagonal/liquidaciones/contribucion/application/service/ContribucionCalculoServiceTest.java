package um.haberes.core.hexagonal.liquidaciones.contribucion.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.configuracion.recibo.application.config.ReciboProperties;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ConciliacionContribuciones;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.RubroContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.TipoContribucion;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.application.service.LiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.model.ControlEntity;
import um.haberes.core.model.SeguridadSocialEntity;
import um.haberes.core.model.internal.AfipContext;
import um.haberes.core.service.ControlService;
import um.haberes.core.service.SeguridadSocialService;
import um.haberes.core.service.internal.AfipContextService;

@ExtendWith(MockitoExtension.class)
class ContribucionCalculoServiceTest {

    @Mock
    private LiquidacionService liquidacionService;
    @Mock
    private ControlService controlService;
    @Mock
    private AfipContextService afipContextService;
    @Mock
    private ControlContribucionService controlContribucionService;
    @Mock
    private SeguridadSocialService seguridadSocialService;
    @Mock
    private ReciboProperties properties;

    @InjectMocks
    private ContribucionCalculoService service;

    private final ControlEntity control = new ControlEntity();
    private final Liquidacion liquidacion = Liquidacion.builder()
            .legajoId(1L)
            .anho(2026)
            .mes(11)
            .persona(Persona.builder().cuil("20123456789").apellido("Pérez").nombre("Ana").build())
            .build();

    @BeforeEach
    void setUp() {
        when(controlService.findByPeriodoOpcional(2026, 11)).thenReturn(Optional.of(control));
        when(controlContribucionService.findAll(2026, 11)).thenReturn(List.of(
                concepto("JUBPAT", "Jubilación patronal", 1, "10", "0",
                        RubroContribucion.SEGURIDAD_SOCIAL),
                concepto("ART", "ART", 9, "2", "0", RubroContribucion.ART),
                concepto("SCVO", "Seguro de vida", null, "0", "100", RubroContribucion.OTRO)));
        when(liquidacionService.getLiquidacionesByPeriodo(2026, 11, 0))
                .thenReturn(List.of(liquidacion));
        AfipContext contexto = new AfipContext();
        contexto.setCuil("20123456789");
        contexto.setBaseImponible1(new BigDecimal("1000"));
        contexto.setBaseImponible9(new BigDecimal("1000"));
        when(afipContextService.makeByLegajo(liquidacion, control)).thenReturn(contexto);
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
        SeguridadSocialEntity f931 = new SeguridadSocialEntity();
        f931.setCc351(new BigDecimal("100"));
        f931.setCc301(new BigDecimal("120"));
        when(seguridadSocialService.findByUniqueOpcional(2026, 11)).thenReturn(Optional.of(f931));

        ConciliacionContribuciones resultado = service.conciliar(2026, 11, List.of());

        assertThat(resultado.totalCalculado()).isEqualByComparingTo("220.00");
        assertThat(resultado.totalF931()).isEqualByComparingTo("220.00");
        assertThat(resultado.diferencia()).isEqualByComparingTo("0.00");
        assertThat(resultado.estado()).isEqualTo("OK");
    }

    @Test
    void marcaDiferenciaCuandoNoCoincide() {
        when(properties.getConciliacionTolerancia()).thenReturn(new BigDecimal("1.00"));
        SeguridadSocialEntity f931 = new SeguridadSocialEntity();
        f931.setCc351(new BigDecimal("100"));
        when(seguridadSocialService.findByUniqueOpcional(2026, 11)).thenReturn(Optional.of(f931));

        ConciliacionContribuciones resultado = service.conciliar(2026, 11, List.of());

        assertThat(resultado.diferencia()).isEqualByComparingTo("120.00");
        assertThat(resultado.estado()).isEqualTo("DIFERENCIA");
    }

    @Test
    void marcaSinF931CuandoNoHayDeclaracion() {
        when(properties.getConciliacionTolerancia()).thenReturn(new BigDecimal("1.00"));
        when(seguridadSocialService.findByUniqueOpcional(2026, 11)).thenReturn(Optional.empty());

        ConciliacionContribuciones resultado = service.conciliar(2026, 11, List.of());

        assertThat(resultado.totalF931()).isNull();
        assertThat(resultado.diferencia()).isNull();
        assertThat(resultado.estado()).isEqualTo("SIN_F931");
    }
}
