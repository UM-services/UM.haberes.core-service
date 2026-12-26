package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;

@ExtendWith(MockitoExtension.class)
class CargoLiquidacionCategoriaGatewayAdapterTest {

    @Mock
    private GetCargoLiquidacionesByLegajoUseCase useCase;

    @InjectMocks
    private CargoLiquidacionCategoriaGatewayAdapter adapter;

    @Test
    void mapeaCategoriaIdDelCargo() {
        when(useCase.getCargosByLegajo(54L, 2026, 11)).thenReturn(List.of(
                CargoLiquidacion.builder().cargoLiquidacionId(7L).legajoId(54L).categoriaId(801).build()));

        assertThat(adapter.porLegajo(54L, 2026, 11))
                .singleElement()
                .extracting("categoriaId")
                .isEqualTo(801);
    }
}
