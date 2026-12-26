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

import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.CodigoItem;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;

@ExtendWith(MockitoExtension.class)
class IndividualItemGatewayAdapterTest {

    @Mock
    private GetItemsByLegajoUseCase getItemsByLegajoUseCase;

    @InjectMocks
    private IndividualItemGatewayAdapter adapter;

    @Test
    void usaElNombreDelCodigoCuandoFaltaElNombrePlano() {
        when(getItemsByLegajoUseCase.getItemsByLegajo(1L, 2026, 9)).thenReturn(List.of(
                Item.builder().itemId(2L).codigoId(3).codigoNombre("").importe(new BigDecimal("10"))
                        .codigo(CodigoItem.builder().codigoId(3).nombre("Básico").build()).build()));

        assertThat(adapter.porLegajo(1L, 2026, 9))
                .containsExactly(new um.haberes.core.hexagonal.liquidaciones.individual.domain.model.ItemView(
                        2L, 3, "Básico", new BigDecimal("10")));
    }
}
