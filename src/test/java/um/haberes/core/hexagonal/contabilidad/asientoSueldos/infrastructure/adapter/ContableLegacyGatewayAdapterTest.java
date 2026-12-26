package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.adapter;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.ContableLegacyUseCase;

@ExtendWith(MockitoExtension.class)
class ContableLegacyGatewayAdapterTest {

    @Mock
    private ContableLegacyUseCase contableService;

    @InjectMocks
    private ContableLegacyGatewayAdapter adapter;

    @Test
    void delegaGeneracionPorLegajoYEliminacionPorPeriodo() {
        adapter.generarAsientoPorLegajo(100L, 2026, 11);
        adapter.eliminarImputacionesPorPeriodo(2026, 11);

        verify(contableService).generateByLegajo(100L, 2026, 11);
        verify(contableService).deleteAllByPeriodo(2026, 11);
    }
}
