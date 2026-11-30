package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.TransactionStatus;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionJobEstadoException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EstadoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EtapaArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.InicioArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.RechazoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ArchivoAcreditacionJobRepository;

@ExtendWith(MockitoExtension.class)
class ArchivoAcreditacionJobServiceTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 30);

    @Mock
    private ArchivoAcreditacionJobRepository repository;

    @Mock(lenient = true)
    private TransactionOperations transaction;

    @InjectMocks
    private ArchivoAcreditacionJobService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "staleMinutes", 15L);
        when(transaction.execute(any(TransactionCallback.class))).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(null);
        });
        doAnswer(invocation -> {
            Consumer<TransactionStatus> action = invocation.getArgument(0);
            action.accept(null);
            return null;
        }).when(transaction).executeWithoutResult(any());
    }

    @Test
    void creaUnJobPendienteYCompletoCuandoNoHayDependenciaNiCodigo() {
        ArchivoAcreditacionFiltro filtro = filtro();
        when(repository.findActivo(2026, 11, BancoArchivoAcreditacion.SANTANDER)).thenReturn(Optional.empty());
        when(repository.save(any(ArchivoAcreditacionJob.class))).thenAnswer(invocation -> invocation.getArgument(0));

        InicioArchivoAcreditacionJob inicio = service.crear(BancoArchivoAcreditacion.SANTANDER, filtro, 77L, "login");

        assertThat(inicio.iniciado()).isTrue();
        assertThat(inicio.job().getEstado()).isEqualTo(EstadoArchivoAcreditacionJob.PENDIENTE);
        assertThat(inicio.job().getEtapa()).isEqualTo(EtapaArchivoAcreditacionJob.ENCOLADO);
        assertThat(inicio.job().isCompleto()).isTrue();
        assertThat(inicio.job().getUsuarioId()).isEqualTo(77L);
        assertThat(inicio.job().getUsuarioLogin()).isEqualTo("login");
    }

    @Test
    void devuelveElJobActivoSinCrearOtro() {
        ArchivoAcreditacionJob activo = job(EstadoArchivoAcreditacionJob.EN_PROCESO);
        when(repository.findActivo(2026, 11, BancoArchivoAcreditacion.SANTANDER)).thenReturn(Optional.of(activo));

        InicioArchivoAcreditacionJob inicio = service.crear(BancoArchivoAcreditacion.SANTANDER, filtro(), 77L, "login");

        assertThat(inicio.iniciado()).isFalse();
        assertThat(inicio.motivo()).isEqualTo("JOB_EN_CURSO");
        assertThat(inicio.job()).isSameAs(activo);
    }

    @Test
    void rechazaIndividualesEnLaCola() {
        ArchivoAcreditacionFiltro filtro = filtro();
        filtro.setIndividual(true);

        assertThatThrownBy(() -> service.crear(BancoArchivoAcreditacion.SANTANDER, filtro, 77L, "login"))
                .isInstanceOf(ArchivoAcreditacionException.class)
                .hasMessageContaining("masiva");
    }

    @Test
    void completaElJobConElArchivoYGuardaElContenido() {
        ArchivoAcreditacionJob job = job(EstadoArchivoAcreditacionJob.EN_PROCESO);
        job.setTotalLegajos(2);
        when(repository.findById("job-1")).thenReturn(Optional.of(job));
        when(repository.save(any(ArchivoAcreditacionJob.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArchivoAcreditacion archivo = ArchivoAcreditacion.builder()
                .nombreArchivo("santander-2026-11.txt")
                .contenido("H".repeat(650).getBytes())
                .cantidad(1)
                .total(new BigDecimal("1000.00"))
                .rechazos(List.of(RechazoAcreditacion.builder().legajoId(2L).motivo("Error de CBU").build()))
                .build();

        service.completar("job-1", archivo);

        assertThat(job.getEstado()).isEqualTo(EstadoArchivoAcreditacionJob.COMPLETADO);
        assertThat(job.getCantidad()).isEqualTo(1);
        assertThat(job.getTotal()).isEqualByComparingTo("1000.00");
        assertThat(job.getHashSha256()).hasSize(64);
        assertThat(job.getRechazosJson()).contains("Error de CBU");
        verify(repository).saveContenido(any(), any(), any(), any());
    }

    @Test
    void reintentaUnJobEnError() {
        ArchivoAcreditacionJob job = job(EstadoArchivoAcreditacionJob.ERROR);
        job.setMensaje("falló");
        when(repository.findById("job-1")).thenReturn(Optional.of(job));
        when(repository.save(any(ArchivoAcreditacionJob.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ArchivoAcreditacionJob reintentado = service.reintentar("job-1");

        assertThat(reintentado.getEstado()).isEqualTo(EstadoArchivoAcreditacionJob.PENDIENTE);
        assertThat(reintentado.getMensaje()).isNull();
    }

    @Test
    void noReintentaUnJobCompletado() {
        when(repository.findById("job-1")).thenReturn(Optional.of(job(EstadoArchivoAcreditacionJob.COMPLETADO)));

        assertThatThrownBy(() -> service.reintentar("job-1"))
                .isInstanceOf(ArchivoAcreditacionJobEstadoException.class);
    }

    @Test
    void recuperaVencidosYReseteaAlArrancar() {
        when(repository.marcarErrorProcesosVencidos(any(), any())).thenReturn(2);
        when(repository.marcarErrorProcesosEnCurso(any())).thenReturn(1);

        assertThat(service.recuperarVencidos(15)).isEqualTo(2);
        assertThat(service.resetOnStartup()).isEqualTo(1);
    }

    private static ArchivoAcreditacionFiltro filtro() {
        return ArchivoAcreditacionFiltro.builder()
                .anho(2026)
                .mes(11)
                .fechaPago(FECHA)
                .numEnvio(1)
                .salida("T")
                .dependenciaId(0)
                .codigoId(0)
                .cci(false)
                .individual(false)
                .build();
    }

    private static ArchivoAcreditacionJob job(EstadoArchivoAcreditacionJob estado) {
        return ArchivoAcreditacionJob.builder()
                .jobId("job-1")
                .banco(BancoArchivoAcreditacion.SANTANDER)
                .estado(estado)
                .etapa(EtapaArchivoAcreditacionJob.PREPARANDO)
                .anho(2026)
                .mes(11)
                .fechaPago(FECHA)
                .numEnvio(1)
                .salida("T")
                .dependenciaId(0)
                .codigoId(0)
                .completo(true)
                .heartbeat(LocalDateTime.now())
                .build();
    }
}
