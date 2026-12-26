package um.haberes.core.hexagonal.personas.persona.infrastructure.adapter;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByAnhoAndMesBetweenUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LiquidacionPersonaLegajosGatewayAdapterTest {

    @Mock
    private GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;
    @Mock
    private GetLiquidacionesByAnhoAndMesBetweenUseCase getLiquidacionesByAnhoAndMesBetweenUseCase;
    @InjectMocks
    private LiquidacionPersonaLegajosGatewayAdapter adapter;

    @Test
    void legajosLiquidadosQuedanUnicosYElRangoConservaElOrden() {
        when(getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(2026, 11, 0)).thenReturn(List.of(
                Liquidacion.builder().legajoId(1002L).build(),
                Liquidacion.builder().legajoId(1001L).build(),
                Liquidacion.builder().legajoId(1002L).build()));
        when(getLiquidacionesByAnhoAndMesBetweenUseCase.getLiquidacionesByAnhoAndMesBetween(2026, 7, 12))
                .thenReturn(List.of(Liquidacion.builder().legajoId(1001L).build(),
                        Liquidacion.builder().legajoId(1003L).build()));

        assertThat(adapter.legajosLiquidados(2026, 11)).containsExactly(1002L, 1001L);
        assertThat(adapter.legajosLiquidadosEntre(2026, 7, 12)).containsExactly(1001L, 1003L);
    }
}
