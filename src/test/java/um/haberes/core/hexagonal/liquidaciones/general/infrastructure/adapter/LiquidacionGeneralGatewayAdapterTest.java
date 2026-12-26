package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.adapter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LiquidacionGeneralGatewayAdapterTest {

    @Mock
    private GetLiquidacionByUniqueKeyUseCase getLiquidacionByUniqueKeyUseCase;
    @Mock
    private GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;
    @InjectMocks
    private LiquidacionGeneralGatewayAdapter adapter;

    @Test
    void mapeaClaveUnicaYPeriodoConTodosLosCampos() {
        Liquidacion liquidacion = Liquidacion.builder()
                .liquidacionId(1L).legajoId(1001L).anho(2026).mes(11).bloqueado((byte) 1)
                .estado(1).liquida("S").totalRemunerativo(new BigDecimal("100.00"))
                .totalNoRemunerativo(new BigDecimal("5.00")).totalDeduccion(new BigDecimal("10.00"))
                .totalNeto(new BigDecimal("95.00")).fechaLiquidacion(OffsetDateTime.parse("2026-11-30T00:00:00Z"))
                .fechaAcreditacion(OffsetDateTime.parse("2026-12-01T00:00:00Z")).dependenciaId(7).salida("T")
                .build();
        when(getLiquidacionByUniqueKeyUseCase.getLiquidacionByUniqueKey(1001L, 2026, 11))
                .thenReturn(Optional.of(liquidacion));
        when(getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(2026, 11))
                .thenReturn(List.of(liquidacion));

        var unica = adapter.porClaveUnica(1001L, 2026, 11).orElseThrow();
        assertThat(unica.liquidacionId()).isEqualTo(1L);
        assertThat(unica.legajoId()).isEqualTo(1001L);
        assertThat(unica.bloqueado()).isEqualTo((byte) 1);
        assertThat(unica.totalNeto()).isEqualByComparingTo("95.00");
        assertThat(unica.dependenciaId()).isEqualTo(7);
        assertThat(unica.salida()).isEqualTo("T");
        assertThat(adapter.porPeriodo(2026, 11)).containsExactly(unica);
    }
}
