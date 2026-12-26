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

import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.NovedadView;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadViewsUseCase;

@ExtendWith(MockitoExtension.class)
class IndividualNovedadGatewayAdapterTest {

    @Mock
    private GetNovedadViewsUseCase getNovedadViewsUseCase;

    @InjectMocks
    private IndividualNovedadGatewayAdapter adapter;

    @Test
    void porLegajoMapeaLaVistaDelSliceDueno() {
        when(getNovedadViewsUseCase.porLegajo(1L, 2026, 11)).thenReturn(List.of(
                new um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadView(
                        7L, 16, "PRESENTISMO", new BigDecimal("100"), "N", "obs", null)));

        assertThat(adapter.porLegajo(1L, 2026, 11)).containsExactly(
                new NovedadView(7L, 16, "PRESENTISMO", new BigDecimal("100"), "N", "obs", null));
    }
}
