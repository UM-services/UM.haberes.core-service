package um.haberes.core.hexagonal.liquidaciones.individual.application.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.reglas.application.service.ReglasElegibilidadLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.model.LiquidacionReglasView;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.model.PersonaReglasView;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.CargosActivosReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.CargosClaseReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.ControlPeriodoReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.LiquidacionAnteriorReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.NovedadesReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.PersonaElegibilidadReglasGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.LiquidacionGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.NovedadGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.LiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.AccionesLiquidacionIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.EstadoProcesoIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.ResultadoProcesoIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.infrastructure.adapter.ReglasIndividualGatewayAdapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LiquidacionIndividualReglasTest {

    private static final Long LEGAJO = 1001L;

    private static final Integer ANHO = 2026;

    private static final Integer MES = 11;

    @Mock
    private LiquidacionAnteriorReglasGateway liquidacionAnteriorGateway;

    @Mock
    private ControlPeriodoReglasGateway controlPeriodoGateway;

    @Mock
    private PersonaElegibilidadReglasGateway personaGateway;

    @Mock
    private CargosActivosReglasGateway cargosActivosGateway;

    @Mock
    private CargosClaseReglasGateway cargosClaseGateway;

    @Mock
    private NovedadesReglasGateway novedadesGateway;

    @Mock
    private NovedadGateway novedadGateway;

    private LiquidacionIndividualReglas reglas;

    @BeforeEach
    void setUp() {
        ReglasElegibilidadLiquidacion reglasCompartidas = new ReglasElegibilidadLiquidacion(
                liquidacionAnteriorGateway, controlPeriodoGateway, personaGateway, cargosActivosGateway,
                cargosClaseGateway, novedadesGateway);
        reglas = new LiquidacionIndividualReglas(
                new ReglasIndividualGatewayAdapter(reglasCompartidas), novedadGateway);
    }

    @Test
    void accionesSinLiquidacionNiControlNoHabilitanProcesos() {
        AccionesLiquidacionIndividual acciones = reglas.acciones(Optional.empty(), false);

        assertThat(acciones.puedeGenerarCargos()).isFalse();
        assertThat(acciones.puedeLiquidar()).isFalse();
        assertThat(acciones.puedeEliminarLiquidacion()).isFalse();
        assertThat(acciones.puedeEditarNovedades()).isTrue();
        assertThat(acciones.bloqueado()).isFalse();
        assertThat(acciones.motivoBloqueo()).isNull();
    }

    @Test
    void accionesConControlHabilitanGenerarYLiquidar() {
        AccionesLiquidacionIndividual acciones = reglas.acciones(Optional.empty(), true);

        assertThat(acciones.puedeGenerarCargos()).isTrue();
        assertThat(acciones.puedeLiquidar()).isTrue();
        assertThat(acciones.puedeEliminarLiquidacion()).isFalse();
    }

    @Test
    void accionesConLiquidacionBloqueadaInformanMotivo() {
        AccionesLiquidacionIndividual acciones = reglas.acciones(Optional.of(liquidacion((byte) 1, 1, "S")), true);

        assertThat(acciones.bloqueado()).isTrue();
        assertThat(acciones.puedeGenerarCargos()).isFalse();
        assertThat(acciones.motivoBloqueo()).contains("bloqueada");
    }

    @Test
    void bloqueoRechazaSinForzarYAceptaConForzar() {
        Optional<LiquidacionView> bloqueada = Optional.of(liquidacion((byte) 1, 1, "S"));

        ResultadoProcesoIndividual sinForzar = reglas.bloquearSiCorresponde(bloqueada, false).orElseThrow();
        assertThat(sinForzar.resultado()).isEqualTo(EstadoProcesoIndividual.BLOQUEADA);
        assertThat(reglas.bloquearSiCorresponde(bloqueada, true)).isEmpty();
        assertThat(reglas.bloquearSiCorresponde(Optional.of(liquidacion((byte) 0, 1, "S")), false)).isEmpty();
    }

    @Test
    void personaInexistenteNoEsLiquidable() {
        when(personaGateway.porLegajo(LEGAJO)).thenReturn(Optional.empty());

        ResultadoProcesoIndividual resultado = reglas.validarPersona(LEGAJO, ANHO, MES).orElseThrow();

        assertThat(resultado.resultado()).isEqualTo(EstadoProcesoIndividual.PERSONA_INEXISTENTE);
        verify(liquidacionAnteriorGateway, never()).porPeriodoAnterior(LEGAJO, ANHO, MES);
    }

    @Test
    void personaActivaYLiquidaEsLiquidable() {
        when(personaGateway.porLegajo(LEGAJO)).thenReturn(Optional.of(new PersonaReglasView(1, "S")));

        assertThat(reglas.validarPersona(LEGAJO, ANHO, MES)).isEmpty();
    }

    @Test
    void personaEnBajaConLiquidacionAnteriorActivaNoEsLiquidable() {
        when(personaGateway.porLegajo(LEGAJO)).thenReturn(Optional.of(new PersonaReglasView(9, "N")));
        when(liquidacionAnteriorGateway.porPeriodoAnterior(LEGAJO, ANHO, MES))
                .thenReturn(Optional.of(new LiquidacionReglasView(1, "S")));

        ResultadoProcesoIndividual resultado = reglas.validarPersona(LEGAJO, ANHO, MES).orElseThrow();

        assertThat(resultado.resultado()).isEqualTo(EstadoProcesoIndividual.SIN_LIQUIDACION_ANTERIOR);
    }

    @Test
    void personaNoLiquidableConAnteriorEnBajaCorrigeElDato() {
        when(personaGateway.porLegajo(LEGAJO)).thenReturn(Optional.of(new PersonaReglasView(9, "S")));
        when(liquidacionAnteriorGateway.porPeriodoAnterior(LEGAJO, ANHO, MES))
                .thenReturn(Optional.of(new LiquidacionReglasView(9, "S")));

        ResultadoProcesoIndividual resultado = reglas.validarPersona(LEGAJO, ANHO, MES).orElseThrow();

        assertThat(resultado.resultado()).isEqualTo(EstadoProcesoIndividual.PERSONA_NO_LIQUIDABLE);
        verify(personaGateway).marcarNoLiquida(LEGAJO);
    }

    @Test
    void periodoConNovedadEspecialEsLiquidableSinConsultarCargos() {
        boolean liquidable = reglas.periodoLiquidable(LEGAJO, ANHO, MES,
                List.of(3));

        assertThat(liquidable).isTrue();
        verify(cargosActivosGateway, never()).tieneCargosActivos(LEGAJO, ANHO, MES);
    }

    @Test
    void periodoSinCargosNiNovedadesEspecialesNoEsLiquidable() {
        when(cargosActivosGateway.tieneCargosActivos(LEGAJO, ANHO, MES)).thenReturn(false);
        when(cargosClaseGateway.tieneCargosConClase(LEGAJO, ANHO, MES)).thenReturn(false);

        assertThat(reglas.periodoLiquidable(LEGAJO, ANHO, MES, List.of(16))).isFalse();
    }

    @Test
    void periodoConCargosConClaseEsLiquidable() {
        when(cargosActivosGateway.tieneCargosActivos(LEGAJO, ANHO, MES)).thenReturn(false);
        when(cargosClaseGateway.tieneCargosConClase(LEGAJO, ANHO, MES)).thenReturn(true);

        assertThat(reglas.periodoLiquidable(LEGAJO, ANHO, MES, List.of())).isTrue();
    }

    private LiquidacionView liquidacion(byte bloqueado, int estado, String liquida) {
        return new LiquidacionView(1L, 1001L, ANHO, MES, bloqueado, estado, liquida, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, null, null, 7, "B");
    }
}
