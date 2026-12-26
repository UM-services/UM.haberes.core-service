package um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.application.exception.AcreditacionPagoException;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.AcreditacionPago;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.EjercicioOrdenPago;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.OrdenPagoRequest;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.ProveedorMovimientoOrdenPago;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.out.EjercicioOrdenPagoGateway;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.out.ProveedorMovimientoOrdenPagoGateway;

@ExtendWith(MockitoExtension.class)
class OrdenPagoServiceTest {
    private static final OffsetDateTime FECHA = OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC);
    @Mock private EjercicioOrdenPagoGateway ejercicioService;
    @Mock private AcreditacionPagoService acreditacionPagoService;
    @Mock private ProveedorMovimientoOrdenPagoGateway proveedorMovimientoService;
    @InjectMocks private OrdenPagoService ordenPagoService;
    private OrdenPagoRequest request;

    @BeforeEach
    void setUp() {
        request = new OrdenPagoRequest(2026, 11, FECHA, new BigDecimal("1000.00"), BigDecimal.ZERO, false, null);
    }

    @Test
    void creaElComprobanteYLaAcreditacionDePagoCuandoNoExisten() {
        when(ejercicioService.findByFecha(FECHA)).thenReturn(new EjercicioOrdenPago(2026));
        when(acreditacionPagoService.findByUnique(2026, 11, FECHA))
                .thenThrow(new AcreditacionPagoException(2026, 11, FECHA));
        when(proveedorMovimientoService.findLastOrdenPago(2026))
                .thenReturn(ProveedorMovimientoOrdenPago.builder().numeroComprobante(5L).build());
        when(proveedorMovimientoService.addOrdenPago(2026, 2026, 11, FECHA, 6L))
                .thenReturn(ProveedorMovimientoOrdenPago.builder().proveedorMovimientoId(99L).comprobanteId(6)
                        .prefijo(2026).numeroComprobante(6L).build());
        when(acreditacionPagoService.add(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(ordenPagoService.generateOrdenPago(request)).isTrue();

        verify(proveedorMovimientoService).addOrdenPago(2026, 2026, 11, FECHA, 6L);
        ArgumentCaptor<AcreditacionPago> pago = ArgumentCaptor.forClass(AcreditacionPago.class);
        verify(acreditacionPagoService).add(pago.capture());
        assertThat(pago.getValue().getTotalSantander()).isEqualByComparingTo("1000.00");
        assertThat(pago.getValue().getNumeroComprobantePago()).isEqualTo(6L);
        verify(acreditacionPagoService, never()).update(any(), any());
    }

    @Test
    void reutilizaLaOrdenExistenteYAcumulaLosTotales() {
        AcreditacionPago existente = AcreditacionPago.builder().acreditacionPagoId(7L).anho(2026).mes(11)
                .fechaPago(FECHA).totalSantander(new BigDecimal("1000.00")).totalOtrosBancos(BigDecimal.ZERO)
                .comprobanteIdPago(6).puntoVentaPago(2026).numeroComprobantePago(3L).build();
        when(ejercicioService.findByFecha(FECHA)).thenReturn(new EjercicioOrdenPago(2026));
        when(acreditacionPagoService.findByUnique(2026, 11, FECHA)).thenReturn(existente);
        when(proveedorMovimientoService.findByOrdenPago(2026, 3L))
                .thenReturn(ProveedorMovimientoOrdenPago.builder().proveedorMovimientoId(88L).comprobanteId(6)
                        .prefijo(2026).numeroComprobante(3L).build());
        request.setTotalSantander(BigDecimal.ZERO);
        request.setTotalOtrosBancos(new BigDecimal("250.50"));

        assertThat(ordenPagoService.generateOrdenPago(request)).isTrue();

        ArgumentCaptor<AcreditacionPago> pago = ArgumentCaptor.forClass(AcreditacionPago.class);
        verify(acreditacionPagoService).update(pago.capture(), eq(7L));
        assertThat(pago.getValue().getTotalSantander()).isEqualByComparingTo("1000.00");
        assertThat(pago.getValue().getTotalOtrosBancos()).isEqualByComparingTo("250.50");
        verify(acreditacionPagoService, never()).add(any());
        verify(proveedorMovimientoService, never()).addOrdenPago(any(), any(), any(), any(), any());
    }

    @Test
    void elIndividualNoGeneraOrdenDePago() {
        request.setIndividual(true);
        assertThat(ordenPagoService.generateOrdenPago(request)).isTrue();
        verify(ejercicioService, never()).findByFecha(any());
    }

    @Test
    void propagaElErrorSiTesoreriaNoResponde() {
        when(ejercicioService.findByFecha(FECHA)).thenReturn(new EjercicioOrdenPago(2026));
        when(acreditacionPagoService.findByUnique(2026, 11, FECHA))
                .thenThrow(new AcreditacionPagoException(2026, 11, FECHA));
        when(proveedorMovimientoService.findLastOrdenPago(2026)).thenReturn(null);
        when(proveedorMovimientoService.addOrdenPago(any(), any(), any(), any(), any()))
                .thenThrow(new IllegalStateException("tesorería caída"));

        assertThatThrownBy(() -> ordenPagoService.generateOrdenPago(request))
                .isInstanceOf(IllegalStateException.class);
    }
}
