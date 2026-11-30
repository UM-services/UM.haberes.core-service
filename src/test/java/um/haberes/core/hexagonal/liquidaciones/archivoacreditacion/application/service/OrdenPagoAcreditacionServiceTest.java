package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.application.exception.AcreditacionPagoException;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.application.service.AcreditacionPagoService;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.AcreditacionPago;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EstadoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.OrdenPagoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ArchivoAcreditacionJobRepository;
import um.haberes.core.model.internal.OrdenPagoRequest;
import um.haberes.core.service.facade.OrdenPagoService;

@ExtendWith(MockitoExtension.class)
class OrdenPagoAcreditacionServiceTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 30);

    @Mock
    private ArchivoAcreditacionJobRepository repository;

    @Mock
    private AcreditacionPagoService acreditacionPagoService;

    @Mock
    private OrdenPagoService ordenPagoService;

    @InjectMocks
    private OrdenPagoAcreditacionService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "prefijoDefault", 15);
    }

    @Test
    void generaLaOrdenConLosDosArchivosCompletos() {
        ArchivoAcreditacionJob santander = job("job-s", BancoArchivoAcreditacion.SANTANDER,
                new BigDecimal("1000.00"));
        ArchivoAcreditacionJob otros = job("job-o", BancoArchivoAcreditacion.OTROS_BANCOS,
                new BigDecimal("250.50"));
        when(repository.findUltimoCompletadoCompleto(2026, 11, FECHA, BancoArchivoAcreditacion.SANTANDER))
                .thenReturn(Optional.of(santander));
        when(repository.findUltimoCompletadoCompleto(2026, 11, FECHA, BancoArchivoAcreditacion.OTROS_BANCOS))
                .thenReturn(Optional.of(otros));
        AcreditacionPago pago = pago();
        when(acreditacionPagoService.findByUnique(2026, 11, FECHA.atStartOfDay().atOffset(ZoneOffset.UTC)))
                .thenReturn(pago);
        when(ordenPagoService.generateOrdenPago(any())).thenReturn(true);

        OrdenPagoAcreditacion resultado = service.generar(2026, 11, FECHA, false);

        ArgumentCaptor<OrdenPagoRequest> request = ArgumentCaptor.forClass(OrdenPagoRequest.class);
        verify(ordenPagoService).generateOrdenPago(request.capture());
        assertThat(request.getValue().getTotalSantander()).isEqualByComparingTo("1000.00");
        assertThat(request.getValue().getTotalOtrosBancos()).isEqualByComparingTo("250.50");
        assertThat(request.getValue().getPrefijo()).isEqualTo(15);
        assertThat(resultado.existe()).isTrue();
        assertThat(resultado.numeroComprobante()).isEqualTo(9L);
    }

    @Test
    void exigeLosDosArchivosSalvoForzarParcial() {
        when(repository.findUltimoCompletadoCompleto(2026, 11, FECHA, BancoArchivoAcreditacion.SANTANDER))
                .thenReturn(Optional.of(job("job-s", BancoArchivoAcreditacion.SANTANDER, BigDecimal.TEN)));
        when(repository.findUltimoCompletadoCompleto(2026, 11, FECHA, BancoArchivoAcreditacion.OTROS_BANCOS))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.generar(2026, 11, FECHA, false))
                .isInstanceOf(ArchivoAcreditacionException.class)
                .hasMessageContaining("Otros Bancos");
    }

    @Test
    void permiteForzarParcialConUnSoloBanco() {
        ArchivoAcreditacionJob santander = job("job-s", BancoArchivoAcreditacion.SANTANDER,
                new BigDecimal("1000.00"));
        when(repository.findUltimoCompletadoCompleto(2026, 11, FECHA, BancoArchivoAcreditacion.SANTANDER))
                .thenReturn(Optional.of(santander));
        when(repository.findUltimoCompletadoCompleto(2026, 11, FECHA, BancoArchivoAcreditacion.OTROS_BANCOS))
                .thenReturn(Optional.empty());
        when(acreditacionPagoService.findByUnique(2026, 11, FECHA.atStartOfDay().atOffset(ZoneOffset.UTC)))
                .thenThrow(new AcreditacionPagoException(2026, 11, FECHA.atStartOfDay().atOffset(ZoneOffset.UTC)))
                .thenReturn(pago());
        when(ordenPagoService.generateOrdenPago(any())).thenReturn(true);

        assertThat(service.generar(2026, 11, FECHA, true).existe()).isTrue();
    }

    @Test
    void elEstadoInformaSinArchivoCuandoFaltaUnBanco() {
        when(repository.findUltimoCompletadoCompleto(2026, 11, FECHA, BancoArchivoAcreditacion.SANTANDER))
                .thenReturn(Optional.of(job("job-s", BancoArchivoAcreditacion.SANTANDER, BigDecimal.TEN)));
        when(repository.findUltimoCompletadoCompleto(2026, 11, FECHA, BancoArchivoAcreditacion.OTROS_BANCOS))
                .thenReturn(Optional.empty());
        when(acreditacionPagoService.findByUnique(2026, 11, FECHA.atStartOfDay().atOffset(ZoneOffset.UTC)))
                .thenThrow(new AcreditacionPagoException(2026, 11, FECHA.atStartOfDay().atOffset(ZoneOffset.UTC)));

        OrdenPagoAcreditacion estado = service.estado(2026, 11, FECHA);

        assertThat(estado.bancos()).hasSize(2);
        assertThat(estado.bancos().get(0).jobId()).isEqualTo("job-s");
        assertThat(estado.bancos().get(1).jobId()).isNull();
        assertThat(estado.existe()).isFalse();
    }

    private static ArchivoAcreditacionJob job(String jobId, BancoArchivoAcreditacion banco, BigDecimal total) {
        return ArchivoAcreditacionJob.builder()
                .jobId(jobId)
                .banco(banco)
                .estado(EstadoArchivoAcreditacionJob.COMPLETADO)
                .anho(2026)
                .mes(11)
                .fechaPago(FECHA)
                .completo(true)
                .cantidad(1)
                .total(total)
                .build();
    }

    private static AcreditacionPago pago() {
        return AcreditacionPago.builder()
                .acreditacionPagoId(7L)
                .anho(2026)
                .mes(11)
                .fechaPago(FECHA.atStartOfDay().atOffset(ZoneOffset.UTC))
                .puntoVentaPago(15)
                .numeroComprobantePago(9L)
                .totalSantander(new BigDecimal("1000.00"))
                .totalOtrosBancos(new BigDecimal("250.50"))
                .build();
    }
}
