package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlByPeriodoUseCase;

@ExtendWith(MockitoExtension.class)
class ControlItemDetalleGatewayAdapterTest {
    @Mock private GetControlByPeriodoUseCase controlUseCase;
    @InjectMocks private ControlItemDetalleGatewayAdapter adapter;

    @Test
    void porcentajesDelControl() {
        Control control = Control.builder().jubilaem(new BigDecimal("11")).inssjpem(new BigDecimal("3"))
                .osociaem(new BigDecimal("3")).build();
        when(controlUseCase.findByPeriodoOpcional(2026, 11)).thenReturn(Optional.of(control));
        var result = adapter.porcentajesPorPeriodo(2026, 11);
        assertThat(result).isPresent();
        assertThat(result.get().jubilaem()).isEqualByComparingTo("11");
        assertThat(result.get().inssjpem()).isEqualByComparingTo("3");
        assertThat(result.get().osociaem()).isEqualByComparingTo("3");
    }

    @Test
    void sinControlDevuelveVacio() {
        when(controlUseCase.findByPeriodoOpcional(2026, 1)).thenReturn(Optional.empty());
        assertThat(adapter.porcentajesPorPeriodo(2026, 1)).isEmpty();
    }
}
