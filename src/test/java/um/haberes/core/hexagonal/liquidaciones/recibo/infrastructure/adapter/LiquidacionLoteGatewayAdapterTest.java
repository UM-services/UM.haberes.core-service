package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.adapter;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LiquidacionLoteGatewayAdapterTest {

    @Mock
    private GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;
    @InjectMocks
    private LiquidacionLoteGatewayAdapter adapter;

    @Test
    void legajosLiquidadosQuedanUnicos() {
        when(getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(2026, 11, 0)).thenReturn(List.of(
                Liquidacion.builder().legajoId(1L).build(), Liquidacion.builder().legajoId(1L).build(),
                Liquidacion.builder().legajoId(2L).build()));

        assertThat(adapter.legajosLiquidados(2026, 11)).containsExactly(1L, 2L);
    }
}
