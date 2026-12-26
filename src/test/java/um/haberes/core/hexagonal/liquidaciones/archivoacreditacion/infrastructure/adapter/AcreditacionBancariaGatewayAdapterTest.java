package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ExcluidoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoBancoView;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.in.GenerarOrdenPagoBancarioUseCase;
import um.haberes.core.hexagonal.liquidaciones.excluido.domain.model.Excluido;
import um.haberes.core.hexagonal.liquidaciones.excluido.domain.ports.in.ExcluidoUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.in.LegajoBancoUseCase;

@ExtendWith(MockitoExtension.class)
class AcreditacionBancariaGatewayAdapterTest {

    @Mock private LegajoBancoUseCase legajoBancoService;
    @Mock private ExcluidoUseCase excluidoService;
    @Mock private GenerarOrdenPagoBancarioUseCase ordenPagoService;

    @InjectMocks
    private AcreditacionBancariaGatewayAdapter adapter;

    @Test
    void mapeaFilasBancariasYExcluidos() {
        LegajoBanco entity = new LegajoBanco();
        entity.setLegajoBancoId(7L);
        entity.setLegajoId(100L);
        entity.setAnho(2026);
        entity.setMes(11);
        entity.setCbu("0720000000000000000001");
        entity.setFijo(new BigDecimal("10"));
        entity.setPorcentaje(new BigDecimal("20"));
        entity.setResto((byte) 1);
        entity.setAcreditado(new BigDecimal("500"));
        when(legajoBancoService.findAllSantander("T", 2026, 11, 0)).thenReturn(List.of(entity));
        Excluido excluido = new Excluido();
        excluido.setLegajoId(200L);
        when(excluidoService.findAllByPeriodo(2026, 11)).thenReturn(List.of(excluido));

        List<LegajoBancoView> filas = adapter.legajosSantander("T", 2026, 11, 0);
        List<ExcluidoView> excluidos = adapter.excluidosPorPeriodo(2026, 11);

        assertThat(filas).hasSize(1);
        assertThat(filas.get(0).getLegajoBancoId()).isEqualTo(7L);
        assertThat(filas.get(0).getAcreditado()).isEqualByComparingTo("500");
        assertThat(excluidos).containsExactly(new ExcluidoView(200L));
    }

    @Test
    void generaLaOrdenDePagoConLosDatosDelArchivo() {
        OffsetDateTime fecha = OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC);

        adapter.generarOrdenPago(2026, 11, fecha, new BigDecimal("1000"), new BigDecimal("250"), false, 15);

        verify(ordenPagoService).generarOrdenPago(2026, 11, fecha, new BigDecimal("1000"),
                new BigDecimal("250"), false, 15);
    }
}
