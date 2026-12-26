package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.AsientoSueldosException;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AcreditacionAsiento;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoPersistido;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPeriodo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPropuesta;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.DatosAsientoSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.LegajoContabilidadAsiento;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AcreditacionAsientoGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AsientoSueldosDatosGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AsientoSueldosEscrituraPort;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.ContableLegacyGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.ItemAsientoGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.LegajoContabilidadAsientoGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporteView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoSueldoView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoTotalView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.SeguridadSocialView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalMensualView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalidaView;

@ExtendWith(MockitoExtension.class)
class AsientoSueldosServiceTest {

    private static final Integer ANHO = 2026;
    private static final Integer MES = 11;
    private static final BigDecimal CUENTA_SUELDOS = new BigDecimal("100.1");
    private static final BigDecimal CUENTA_APORTES = new BigDecimal("200.1");

    @Mock AcreditacionAsientoGateway acreditacionGateway;
    @Mock LegajoContabilidadAsientoGateway legajoContabilidadGateway;
    @Mock ItemAsientoGateway itemGateway;
    @Mock AsientoSueldosEscrituraPort escritura;
    @Mock AsientoSueldosDatosGateway datosCrossSlice;
    @Mock ContableLegacyGateway contableCrossSlice;

    @InjectMocks
    AsientoSueldosService service;

    private AcreditacionAsiento acreditacion() {
        return AcreditacionAsiento.builder().acreditacionId(1L).anho(ANHO).mes(MES).acreditado((byte) 0)
                .fechaContable(OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC))
                .ordenContable(140).sueldosOriginal(new BigDecimal("1000"))
                .sueldosAjustados(new BigDecimal("1000"))
                .contribucionesPatronales(new BigDecimal("150")).build();
    }

    private List<AsientoSueldosLinea> lineas() {
        return List.of(
                new AsientoSueldosLinea(CUENTA_SUELDOS, "Sueldos", (byte) 1, new BigDecimal("1000"),
                        "Sueldos 11/2026", true, new BigDecimal("1000")),
                new AsientoSueldosLinea(new BigDecimal("20101010002"), "Sueldos a pagar", (byte) 0,
                        new BigDecimal("700"), "Sueldos 11/2026", false, new BigDecimal("700")),
                new AsientoSueldosLinea(new BigDecimal("30101020002"), "Resultado", (byte) 0,
                        new BigDecimal("300"), "Sueldos 11/2026", false, new BigDecimal("300")));
    }

    private void insumosDelPeriodo() {
        lenient().when(datosCrossSlice.totalesMensuales(ANHO, MES)).thenReturn(List.of(
                new TotalMensualView(84, new BigDecimal("50"))));
        lenient().when(datosCrossSlice.seguridadSocial(ANHO, MES)).thenReturn(Optional.of(
                new SeguridadSocialView(new BigDecimal("150"), new BigDecimal("210"))));
        lenient().when(datosCrossSlice.imputadoTotal(ANHO, MES)).thenReturn(
                new ImputadoTotalView(new BigDecimal("1000")));
        lenient().when(datosCrossSlice.imputadosSueldo(ANHO, MES)).thenReturn(List.of(
                new ImputadoSueldoView(CUENTA_SUELDOS, new BigDecimal("1000"))));
        lenient().when(datosCrossSlice.imputadosAporte(ANHO, MES)).thenReturn(List.of(
                new ImputadoAporteView(CUENTA_APORTES, BigDecimal.ONE)));
        lenient().when(datosCrossSlice.cuentas()).thenReturn(Map.of(
                CUENTA_SUELDOS, "Sueldos",
                CUENTA_APORTES, "Aportes",
                new BigDecimal("20101010002"), "Sueldos a pagar"));
        lenient().when(itemGateway.importePorLegajoYCodigos(any(), any(), any(), any()))
                .thenReturn(Optional.empty());
    }

    @Test
    void proponeConLosInsumosDelPeriodo() {
        when(acreditacionGateway.porPeriodo(ANHO, MES)).thenReturn(Optional.of(acreditacion()));
        when(datosCrossSlice.totalSalida(ANHO, MES)).thenReturn(
                new TotalSalidaView(new BigDecimal("800"), new BigDecimal("100"), new BigDecimal("700")));
        insumosDelPeriodo();
        when(escritura.consultar(any(), eq(140))).thenReturn(new AsientoPersistido(
                LocalDate.of(2026, 11, 30), 140, "Asiento de Sueldos 11/2026", List.of(),
                BigDecimal.ZERO, BigDecimal.ZERO, true));

        AsientoSueldosPropuesta propuesta = service.proponer(ANHO, MES, null, List.of());

        assertThat(propuesta.concepto()).isEqualTo("Sueldos 11/2026");
        assertThat(propuesta.lineas()).anySatisfy(linea -> {
            assertThat(linea.numeroCuenta()).isEqualByComparingTo("20101010002");
            assertThat(linea.importe()).isEqualByComparingTo("700");
            assertThat(linea.debita()).isZero();
        });
        assertThat(propuesta.lineas()).anySatisfy(linea -> {
            assertThat(linea.numeroCuenta()).isEqualByComparingTo("20101010007");
            assertThat(linea.importe()).isEqualByComparingTo("50");
        });
        assertThat(propuesta.totalSueldos()).isEqualByComparingTo("1000");
        assertThat(propuesta.totalContribuciones()).isEqualByComparingTo("150");
    }

    @Test
    void sinAcreditacionLanzaConflicto() {
        when(acreditacionGateway.porPeriodo(ANHO, MES)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.proponer(ANHO, MES, null, List.of()))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo())
                                .isEqualTo(AsientoSueldosException.Codigo.SIN_ACREDITACION));
    }

    @Test
    void generaYActualizaLaAcreditacion() {
        when(acreditacionGateway.porPeriodo(ANHO, MES)).thenReturn(Optional.of(acreditacion()));
        when(escritura.registrar(any(), eq(140), any(), any(), any())).thenReturn(new AsientoPersistido(
                LocalDate.of(2026, 11, 30), 140, "Asiento de Sueldos 11/2026", lineas(),
                new BigDecimal("1000"), new BigDecimal("1000"), true));

        var resultado = service.generar(new DatosAsientoSueldos(ANHO, MES, 140, "Sueldos 11/2026",
                new BigDecimal("1000"), new BigDecimal("1100"), new BigDecimal("150"), lineas()));

        assertThat(resultado.orden()).isEqualTo(140);
        assertThat(resultado.vinculo()).isEqualTo("Asiento de Sueldos 11/2026");
        assertThat(resultado.cuadra()).isTrue();

        ArgumentCaptor<AcreditacionAsiento> captor = ArgumentCaptor.forClass(AcreditacionAsiento.class);
        verify(acreditacionGateway).actualizar(captor.capture());
        assertThat(captor.getValue().getOrdenContable()).isEqualTo(140);
        assertThat(captor.getValue().getSueldosAjustados()).isEqualByComparingTo("1100");
        assertThat(captor.getValue().getContribucionesPatronales()).isEqualByComparingTo("150");
        assertThat(captor.getValue().getAcreditado()).isEqualTo((byte) 0);
    }

    @Test
    void compensaElAsientoSiFallaLaAcreditacion() {
        when(acreditacionGateway.porPeriodo(ANHO, MES)).thenReturn(Optional.of(acreditacion()));
        when(escritura.registrar(any(), eq(140), any(), any(), any())).thenReturn(new AsientoPersistido(
                LocalDate.of(2026, 11, 30), 140, "Asiento de Sueldos 11/2026", lineas(),
                new BigDecimal("1000"), new BigDecimal("1000"), true));
        doThrow(new RuntimeException("sin conexión")).when(acreditacionGateway).actualizar(any());

        assertThatThrownBy(() -> service.generar(new DatosAsientoSueldos(ANHO, MES, 140,
                "Sueldos 11/2026", BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, lineas())))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo())
                                .isEqualTo(AsientoSueldosException.Codigo.ESCRITURA_FALLIDA));

        verify(escritura).eliminar(any(), eq(140));
    }

    @Test
    void borrarImputacionesEliminaDiferenciasYLegajos() {
        when(legajoContabilidadGateway.diferenciasPorPeriodo(ANHO, MES)).thenReturn(List.of(
                LegajoContabilidadAsiento.builder().legajoContabilidadId(1L).legajoId(10L).anho(ANHO).mes(MES)
                        .diferencia((byte) 1).build()));

        int eliminadas = service.borrarImputaciones(ANHO, MES);

        assertThat(eliminadas).isEqualTo(1);
        verify(contableCrossSlice).eliminarImputacionesPorPeriodo(ANHO, MES);
        verify(legajoContabilidadGateway).eliminar(1L);
    }

    @Test
    void devuelveElEstadoDelPeriodo() {
        when(acreditacionGateway.porPeriodo(ANHO, MES)).thenReturn(Optional.of(acreditacion()));
        when(datosCrossSlice.totalSalida(ANHO, MES)).thenReturn(
                new TotalSalidaView(new BigDecimal("800"), new BigDecimal("100"), new BigDecimal("700")));
        when(datosCrossSlice.imputadoTotal(ANHO, MES)).thenReturn(
                new ImputadoTotalView(new BigDecimal("1000")));
        insumosDelPeriodo();
        when(escritura.consultar(any(), eq(140))).thenReturn(new AsientoPersistido(
                LocalDate.of(2026, 11, 30), 140, "Asiento de Sueldos 11/2026", lineas(),
                new BigDecimal("1000"), new BigDecimal("1000"), true));
        when(legajoContabilidadGateway.diferenciasPorPeriodo(ANHO, MES)).thenReturn(List.of(
                LegajoContabilidadAsiento.builder().legajoContabilidadId(1L).legajoId(10L).anho(ANHO).mes(MES)
                        .diferencia((byte) 1).remunerativo(new BigDecimal("10"))
                        .noRemunerativo(new BigDecimal("5")).build()));

        AsientoSueldosPeriodo periodo = service.getPeriodo(ANHO, MES);

        assertThat(periodo.acreditacion().ordenContable()).isEqualTo(140);
        assertThat(periodo.totales().totalNeto()).isEqualByComparingTo("700");
        assertThat(periodo.totales().totalAportes()).isEqualByComparingTo("150");
        assertThat(periodo.totales().totalLeyesSociales()).isEqualByComparingTo("210");
        assertThat(periodo.asiento().orden()).isEqualTo(140);
        assertThat(periodo.diferencias()).hasSize(1);
        assertThat(periodo.diferencias().get(0).diferencia()).isEqualByComparingTo("-15");
        assertThat(periodo.diferencias().get(0).acumulado()).isEqualByComparingTo("-15");
    }

    @Test
    void rechazaPeriodoInvalido() {
        assertThatThrownBy(() -> service.getPeriodo(ANHO, 13))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo())
                                .isEqualTo(AsientoSueldosException.Codigo.DATOS_INVALIDOS));
    }
}
