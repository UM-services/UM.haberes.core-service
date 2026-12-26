package um.haberes.core.hexagonal.liquidaciones.individual.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.CargoLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;

@ExtendWith(MockitoExtension.class)
class CargoLiquidacionIndividualGatewayAdapterTest {

    @Mock
    private GetCargoLiquidacionesByLegajoUseCase useCase;

    @InjectMocks
    private CargoLiquidacionIndividualGatewayAdapter adapter;

    @Test
    void mapeaCargosDelLegajo() {
        when(useCase.getCargosByLegajo(54L, 2026, 11)).thenReturn(List.of(CargoLiquidacion.builder()
                .cargoLiquidacionId(7L).legajoId(54L).dependenciaId(10).categoriaId(3)
                .categoriaNombre("NO DOCENTE").categoriaBasico(new BigDecimal("50.00"))
                .dependencia(CargoLiquidacion.DependenciaDatos.builder().acronimo("SEA").build())
                .categoria(CategoriaLiquidacion.builder().categoriaId(3).docente((byte) 0).build())
                .build()));

        CargoLiquidacionView view = adapter.porLegajo(54L, 2026, 11).getFirst();

        assertThat(view.cargoLiquidacionId()).isEqualTo(7L);
        assertThat(view.dependenciaAcronimo()).isEqualTo("SEA");
        assertThat(view.categoriaNombre()).isEqualTo("NO DOCENTE");
        assertThat(view.categoriaBasico()).isEqualByComparingTo("50.00");
        assertThat(view.docente()).isFalse();
    }
}
