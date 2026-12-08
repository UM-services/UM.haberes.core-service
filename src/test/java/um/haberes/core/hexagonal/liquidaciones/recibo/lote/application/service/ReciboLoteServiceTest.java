package um.haberes.core.hexagonal.liquidaciones.recibo.lote.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.stream.LongStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.liquidacion.application.service.LiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.recibo.application.exception.ReciboException;
import um.haberes.core.hexagonal.liquidaciones.recibo.application.service.ReciboService;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteItemEntity;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteJobEntity;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.repository.JpaReciboLoteItemRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.repository.JpaReciboLoteJobRepository;

@ExtendWith(MockitoExtension.class)
class ReciboLoteServiceTest {

    @Mock private JpaReciboLoteJobRepository jobRepository;
    @Mock private JpaReciboLoteItemRepository itemRepository;
    @Mock private LiquidacionService liquidacionService;
    @Mock private ReciboService reciboService;
    @Mock private ReciboLoteRunner runner;

    @InjectMocks private ReciboLoteService service;

    @Test
    void iniciaUnLoteConLosLegajosIndicados() {
        when(jobRepository.save(any(ReciboLoteJobEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReciboLoteJobEntity job = service.iniciar(2026, 11, "MENSUAL", List.of(1L, 2L, 1L));

        assertThat(job.getTotal()).isEqualTo(2);
        assertThat(job.getEstado()).isEqualTo("PENDIENTE");
        assertThat(job.getJobId()).isNotBlank();
        verify(itemRepository).saveAll(any());
    }

    @Test
    void rechazaUnPeriodoSinLegajos() {
        when(liquidacionService.getLiquidacionesByPeriodo(2026, 11, 0)).thenReturn(List.of());

        assertThatThrownBy(() -> service.iniciar(2026, 11, "MENSUAL", List.of()))
                .isInstanceOf(ReciboException.class)
                .hasMessageContaining("No hay legajos");
    }

    @Test
    void iniciaUnLoteDeCientoCincuentaLegajos() {
        when(jobRepository.save(any(ReciboLoteJobEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        List<Long> ids = LongStream.rangeClosed(1, 150).boxed().toList();

        ReciboLoteJobEntity job = service.iniciar(2026, 11, "MENSUAL", ids);

        assertThat(job.getTotal()).isEqualTo(150);
        verify(itemRepository).saveAll(anyList());
    }

    @Test
    void reintentaSoloLosItemsConError() {
        ReciboLoteJobEntity job = new ReciboLoteJobEntity();
        job.setJobId("job-1");
        job.setEstado("COMPLETADO_CON_ERRORES");
        job.setProcesados(2);
        job.setEmitidos(1);
        job.setErrores(1);
        ReciboLoteItemEntity emitido = new ReciboLoteItemEntity();
        emitido.setJobId("job-1");
        emitido.setLegajoId(1L);
        emitido.setEstado("EMITIDO");
        ReciboLoteItemEntity error = new ReciboLoteItemEntity();
        error.setJobId("job-1");
        error.setLegajoId(2L);
        error.setEstado("ERROR");
        error.setError("falló");
        when(jobRepository.findById("job-1")).thenReturn(java.util.Optional.of(job));
        when(itemRepository.findAllByJobIdOrderByLegajoIdAsc("job-1"))
                .thenReturn(List.of(emitido, error));
        when(jobRepository.save(any(ReciboLoteJobEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReciboLoteJobEntity resultado = service.reintentar("job-1");

        assertThat(resultado.getEstado()).isEqualTo("PENDIENTE");
        assertThat(resultado.getProcesados()).isEqualTo(1);
        assertThat(resultado.getErrores()).isZero();
        assertThat(error.getEstado()).isEqualTo("PENDIENTE");
        assertThat(error.getError()).isNull();
        assertThat(emitido.getEstado()).isEqualTo("EMITIDO");
        verify(itemRepository).save(error);
    }
}
