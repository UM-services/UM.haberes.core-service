package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EjercicioView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporteView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoSueldoView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoTotalView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.SeguridadSocialView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalMensualView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalidaView;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Cuenta;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Ejercicio;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetCuentaExternaUseCase;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetEjercicioExternoUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporte;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoSueldo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoTotal;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalMensual;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalida;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.model.SeguridadSocial;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.ports.in.GetSeguridadSocialUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.ImputadoAporteService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.ImputadoSueldoService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.ImputadoTotalService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.TotalMensualService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.TotalSalidaService;

@ExtendWith(MockitoExtension.class)
class AsientoSueldosDatosGatewayAdapterTest {

    @Mock private TotalMensualService totalMensualService;
    @Mock private TotalSalidaService totalSalidaService;
    @Mock private ImputadoSueldoService imputadoSueldoService;
    @Mock private ImputadoAporteService imputadoAporteService;
    @Mock private ImputadoTotalService imputadoTotalService;
    @Mock private GetSeguridadSocialUseCase seguridadSocialService;
    @Mock private GetEjercicioExternoUseCase ejercicioService;
    @Mock private GetCuentaExternaUseCase cuentaService;

    @InjectMocks
    private AsientoSueldosDatosGatewayAdapter adapter;

    @Test
    void mapeaLosInsumosDelPeriodo() {
        when(totalMensualService.findAllByPeriodo(2026, 11)).thenReturn(List.of(
                new TotalMensual("u", 2026, 11, 84, new BigDecimal("50"))));
        when(totalSalidaService.findByPeriodo(2026, 11)).thenReturn(
                new TotalSalida("u", 2026, 11, new BigDecimal("800"), new BigDecimal("100"),
                        BigDecimal.ZERO, new BigDecimal("700")));
        when(imputadoTotalService.findByPeriodo(2026, 11)).thenReturn(
                new ImputadoTotal("u", 2026, 11, new BigDecimal("1000")));
        when(imputadoSueldoService.findAllByPeriodo(2026, 11)).thenReturn(List.of(
                new ImputadoSueldo("u", 2026, 11, new BigDecimal("100.1"), new BigDecimal("1000"))));
        when(imputadoAporteService.findAllByPeriodo(2026, 11)).thenReturn(List.of(
                new ImputadoAporte("u", 2026, 11, new BigDecimal("200.1"), BigDecimal.ONE,
                        new BigDecimal("150"))));

        assertThat(adapter.totalesMensuales(2026, 11))
                .containsExactly(new TotalMensualView(84, new BigDecimal("50")));
        assertThat(adapter.totalSalida(2026, 11)).isEqualTo(
                new TotalSalidaView(new BigDecimal("800"), new BigDecimal("100"), new BigDecimal("700")));
        assertThat(adapter.imputadoTotal(2026, 11)).isEqualTo(new ImputadoTotalView(new BigDecimal("1000")));
        assertThat(adapter.imputadosSueldo(2026, 11)).containsExactly(
                new ImputadoSueldoView(new BigDecimal("100.1"), new BigDecimal("1000")));
        assertThat(adapter.imputadosAporte(2026, 11)).containsExactly(
                new ImputadoAporteView(new BigDecimal("200.1"), BigDecimal.ONE));
    }

    @Test
    void agregaSeguridadSocialYCuentasLegacy() {
        SeguridadSocial entity = new SeguridadSocial();
        entity.setCc351(new BigDecimal("1"));
        entity.setCc352(new BigDecimal("2"));
        entity.setCc312(new BigDecimal("3"));
        entity.setCc028(new BigDecimal("4"));
        entity.setCc301(new BigDecimal("5"));
        entity.setCc302(new BigDecimal("6"));
        when(seguridadSocialService.findByUniqueOpcional(2026, 11)).thenReturn(Optional.of(entity));
        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(new BigDecimal("100.1"));
        cuenta.setNombre("Sueldos");
        Cuenta sinNumero = new Cuenta();
        sinNumero.setNombre("Sin cuenta");
        when(cuentaService.findAll()).thenReturn(List.of(cuenta, sinNumero));

        assertThat(adapter.seguridadSocial(2026, 11))
                .contains(new SeguridadSocialView(new BigDecimal("10"), new BigDecimal("21")));
        assertThat(adapter.cuentas()).isEqualTo(Map.of(new BigDecimal("100.1"), "Sueldos"));
    }

    @Test
    void mapeaEjercicio() {
        OffsetDateTime inicio = OffsetDateTime.of(2026, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime fin = OffsetDateTime.of(2026, 12, 31, 0, 0, 0, 0, ZoneOffset.UTC);
        Ejercicio dto = new Ejercicio();
        dto.setFechaInicio(inicio);
        dto.setFechaFinal(fin);
        when(ejercicioService.findByPeriodo(2026, 11)).thenReturn(dto);

        assertThat(adapter.ejercicio(2026, 11)).isEqualTo(new EjercicioView(inicio, fin));
    }
}
