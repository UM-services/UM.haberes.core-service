package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.AsientoSueldosException;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoPersistido;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPeriodo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPropuesta;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.DatosAsientoSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AsientoSueldosEscrituraPort;
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.application.service.LegajoContabilidadService;
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.domain.model.LegajoContabilidad;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.application.exception.AcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.application.service.AcreditacionService;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.model.Acreditacion;
import um.haberes.core.hexagonal.liquidaciones.item.application.service.ItemService;
import um.haberes.core.model.SeguridadSocialEntity;
import um.haberes.core.model.extern.CuentaDto;
import um.haberes.core.model.view.ImputadoAporte;
import um.haberes.core.model.view.ImputadoSueldo;
import um.haberes.core.model.view.ImputadoTotal;
import um.haberes.core.model.view.TotalMensual;
import um.haberes.core.model.view.TotalSalida;
import um.haberes.core.service.SeguridadSocialService;
import um.haberes.core.service.extern.CuentaService;
import um.haberes.core.service.extern.EjercicioService;
import um.haberes.core.service.facade.ContableService;
import um.haberes.core.service.view.ImputadoAporteService;
import um.haberes.core.service.view.ImputadoSueldoService;
import um.haberes.core.service.view.ImputadoTotalService;
import um.haberes.core.service.view.TotalMensualService;
import um.haberes.core.service.view.TotalSalidaService;

@ExtendWith(MockitoExtension.class)
class AsientoSueldosServiceTest {

    private static final Integer ANHO = 2026;
    private static final Integer MES = 11;
    private static final BigDecimal CUENTA_SUELDOS = new BigDecimal("100.1");
    private static final BigDecimal CUENTA_APORTES = new BigDecimal("200.1");

    @Mock AcreditacionService acreditacionService;
    @Mock TotalSalidaService totalSalidaService;
    @Mock TotalMensualService totalMensualService;
    @Mock ImputadoSueldoService imputadoSueldoService;
    @Mock ImputadoAporteService imputadoAporteService;
    @Mock ImputadoTotalService imputadoTotalService;
    @Mock SeguridadSocialService seguridadSocialService;
    @Mock EjercicioService ejercicioService;
    @Mock LegajoContabilidadService legajoContabilidadService;
    @Mock ItemService itemService;
    @Mock CuentaService cuentaService;
    @Mock AsientoSueldosEscrituraPort escritura;
    @Mock ContableService contableService;

    @InjectMocks
    AsientoSueldosService service;

    private Acreditacion acreditacion() {
        return Acreditacion.builder().acreditacionId(1L).anho(ANHO).mes(MES).acreditado((byte) 0)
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
        lenient().when(totalMensualService.findAllByPeriodo(ANHO, MES)).thenReturn(List.of(
                new TotalMensual("u", ANHO, MES, 84, new BigDecimal("50"))));
        lenient().when(seguridadSocialService.findByUniqueOpcional(ANHO, MES)).thenReturn(Optional.of(
                new SeguridadSocialEntity(1L, ANHO, MES, new BigDecimal("10"), new BigDecimal("20"),
                        new BigDecimal("30"), new BigDecimal("40"), new BigDecimal("50"),
                        new BigDecimal("60"))));
        lenient().when(imputadoTotalService.findByPeriodo(ANHO, MES)).thenReturn(
                new ImputadoTotal("u", ANHO, MES, new BigDecimal("1000")));
        lenient().when(imputadoSueldoService.findAllByPeriodo(ANHO, MES)).thenReturn(List.of(
                new ImputadoSueldo("u", ANHO, MES, CUENTA_SUELDOS, new BigDecimal("1000"))));
        lenient().when(imputadoAporteService.findAllByPeriodo(ANHO, MES)).thenReturn(List.of(
                new ImputadoAporte("u", ANHO, MES, CUENTA_APORTES, BigDecimal.ONE,
                        new BigDecimal("150"))));
        lenient().when(cuentaService.findAll()).thenReturn(List.of(
                new CuentaDto(CUENTA_SUELDOS, "Sueldos", (byte) 0, 5, null, null, null, null, null, null,
                        (byte) 1, 1L),
                new CuentaDto(CUENTA_APORTES, "Aportes", (byte) 0, 5, null, null, null, null, null, null,
                        (byte) 1, 2L),
                new CuentaDto(new BigDecimal("20101010002"), "Sueldos a pagar", (byte) 0, 5, null, null,
                        null, null, null, null, (byte) 1, 3L)));
        lenient().when(itemService.getItemsByLegajoAndCodigos(any(), any(), any(), any())).thenReturn(List.of());
    }

    @Test
    void proponeConLosInsumosDelPeriodo() {
        when(acreditacionService.findByPeriodo(ANHO, MES)).thenReturn(acreditacion());
        when(totalSalidaService.findByPeriodo(ANHO, MES)).thenReturn(
                new TotalSalida("u", ANHO, MES, new BigDecimal("800"), new BigDecimal("100"),
                        BigDecimal.ZERO, new BigDecimal("700")));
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
        when(acreditacionService.findByPeriodo(ANHO, MES))
                .thenThrow(new AcreditacionException(ANHO, MES));

        assertThatThrownBy(() -> service.proponer(ANHO, MES, null, List.of()))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo())
                                .isEqualTo(AsientoSueldosException.Codigo.SIN_ACREDITACION));
    }

    @Test
    void generaYActualizaLaAcreditacion() {
        when(acreditacionService.findByPeriodo(ANHO, MES)).thenReturn(acreditacion());
        when(escritura.registrar(any(), eq(140), any(), any(), any())).thenReturn(new AsientoPersistido(
                LocalDate.of(2026, 11, 30), 140, "Asiento de Sueldos 11/2026", lineas(),
                new BigDecimal("1000"), new BigDecimal("1000"), true));
        when(acreditacionService.update(any(), eq(1L))).thenReturn(acreditacion());

        var resultado = service.generar(new DatosAsientoSueldos(ANHO, MES, 140, "Sueldos 11/2026",
                new BigDecimal("1000"), new BigDecimal("1100"), new BigDecimal("150"), lineas()));

        assertThat(resultado.orden()).isEqualTo(140);
        assertThat(resultado.vinculo()).isEqualTo("Asiento de Sueldos 11/2026");
        assertThat(resultado.cuadra()).isTrue();

        ArgumentCaptor<Acreditacion> captor = ArgumentCaptor.forClass(Acreditacion.class);
        verify(acreditacionService).update(captor.capture(), eq(1L));
        assertThat(captor.getValue().getOrdenContable()).isEqualTo(140);
        assertThat(captor.getValue().getSueldosAjustados()).isEqualByComparingTo("1100");
        assertThat(captor.getValue().getContribucionesPatronales()).isEqualByComparingTo("150");
        assertThat(captor.getValue().getAcreditado()).isEqualTo((byte) 0);
    }

    @Test
    void compensaElAsientoSiFallaLaAcreditacion() {
        when(acreditacionService.findByPeriodo(ANHO, MES)).thenReturn(acreditacion());
        when(escritura.registrar(any(), eq(140), any(), any(), any())).thenReturn(new AsientoPersistido(
                LocalDate.of(2026, 11, 30), 140, "Asiento de Sueldos 11/2026", lineas(),
                new BigDecimal("1000"), new BigDecimal("1000"), true));
        when(acreditacionService.update(any(), eq(1L))).thenThrow(new RuntimeException("sin conexión"));

        assertThatThrownBy(() -> service.generar(new DatosAsientoSueldos(ANHO, MES, 140,
                "Sueldos 11/2026", BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, lineas())))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo())
                                .isEqualTo(AsientoSueldosException.Codigo.ESCRITURA_FALLIDA));

        verify(escritura).eliminar(any(), eq(140));
    }

    @Test
    void borrarImputacionesEliminaDiferenciasYLegajos() {
        when(legajoContabilidadService.findAllDiferenciaByPeriodo(ANHO, MES)).thenReturn(List.of(
                LegajoContabilidad.builder().legajoContabilidadId(1L).legajoId(10L).anho(ANHO).mes(MES)
                        .diferencia((byte) 1).build()));

        int eliminadas = service.borrarImputaciones(ANHO, MES);

        assertThat(eliminadas).isEqualTo(1);
        verify(contableService).deleteAllByPeriodo(ANHO, MES);
        verify(legajoContabilidadService).delete(1L);
    }

    @Test
    void devuelveElEstadoDelPeriodo() {
        when(acreditacionService.findByPeriodo(ANHO, MES)).thenReturn(acreditacion());
        when(totalSalidaService.findByPeriodo(ANHO, MES)).thenReturn(
                new TotalSalida("u", ANHO, MES, new BigDecimal("800"), new BigDecimal("100"),
                        BigDecimal.ZERO, new BigDecimal("700")));
        when(imputadoTotalService.findByPeriodo(ANHO, MES)).thenReturn(
                new ImputadoTotal("u", ANHO, MES, new BigDecimal("1000")));
        insumosDelPeriodo();
        when(escritura.consultar(any(), eq(140))).thenReturn(new AsientoPersistido(
                LocalDate.of(2026, 11, 30), 140, "Asiento de Sueldos 11/2026", lineas(),
                new BigDecimal("1000"), new BigDecimal("1000"), true));
        when(legajoContabilidadService.findAllDiferenciaByPeriodo(ANHO, MES)).thenReturn(List.of(
                LegajoContabilidad.builder().legajoContabilidadId(1L).legajoId(10L).anho(ANHO).mes(MES)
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
