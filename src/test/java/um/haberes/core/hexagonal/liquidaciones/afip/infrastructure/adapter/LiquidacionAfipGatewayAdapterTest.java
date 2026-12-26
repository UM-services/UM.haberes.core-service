package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.adapter;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.PersonaLiquidacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LiquidacionAfipGatewayAdapterTest {

    @Mock
    private GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;
    @InjectMocks
    private LiquidacionAfipGatewayAdapter adapter;

    @Test
    void porPeriodoFiscalMapeaLegajoYPersonaFiscal() {
        when(getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(2026, 9)).thenReturn(List.of(
                Liquidacion.builder().legajoId(1001L).persona(PersonaLiquidacion.builder()
                        .legajoId(1001L).cuil("20123456789").apellido("Pérez").nombre("Ana")
                        .estado(0).estadoAfip(1).situacionAfip(1).build()).build(),
                Liquidacion.builder().legajoId(1002L).build()));

        var resultado = adapter.porPeriodoFiscal(2026, 9);

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).legajoId()).isEqualTo(1001L);
        assertThat(resultado.get(0).persona().cuil()).isEqualTo("20123456789");
        assertThat(resultado.get(0).persona().apellidoNombre()).isEqualTo("Pérez, Ana");
        assertThat(resultado.get(1).persona()).isNull();
    }
}
