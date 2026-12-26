package um.haberes.core.hexagonal.etec.hora_escala.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.etec.hora_escala.domain.model.EscalaHoraEtec;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out.EscalaHoraEtecRepository;

@ExtendWith(MockitoExtension.class)
class CopiarEscalaHoraEtecUseCaseImplTest {

    @Mock
    private EscalaHoraEtecRepository repository;

    @InjectMocks
    private CopiarEscalaHoraEtecUseCaseImpl useCase;

    @Test
    void copiaLosTramosApuntandoAlControlNuevo() {
        when(repository.findAllByControlEtecId(5L)).thenReturn(List.of(
                EscalaHoraEtec.builder()
                        .escalaHoraEtecId(9L)
                        .controlEtecId(5L)
                        .categoriaId(2002)
                        .horasDesde(new BigDecimal("0.00"))
                        .horasHasta(new BigDecimal("12.00"))
                        .montoFijo(new BigDecimal("50000.00"))
                        .valorHora(new BigDecimal("5000.00"))
                        .build()));
        when(repository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.copiar(5L, 51L);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<EscalaHoraEtec>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        assertThat(captor.getValue()).singleElement().satisfies(tramo -> {
            assertThat(tramo.getEscalaHoraEtecId()).isNull();
            assertThat(tramo.getControlEtecId()).isEqualTo(51L);
            assertThat(tramo.getCategoriaId()).isEqualTo(2002);
            assertThat(tramo.getHorasDesde()).isEqualByComparingTo("0.00");
            assertThat(tramo.getHorasHasta()).isEqualByComparingTo("12.00");
            assertThat(tramo.getMontoFijo()).isEqualByComparingTo("50000.00");
            assertThat(tramo.getValorHora()).isEqualByComparingTo("5000.00");
        });
    }

    @Test
    void sinTramosNoLlamaAlGuardadoDeLaEscala() {
        when(repository.findAllByControlEtecId(5L)).thenReturn(List.of());

        useCase.copiar(5L, 51L);

        verify(repository, never()).saveAll(any());
    }

    @Test
    void sinControlOrigenODestinoNoHaceNada() {
        useCase.copiar(null, 51L);
        useCase.copiar(5L, null);

        verify(repository, never()).findAllByControlEtecId(any());
        verify(repository, never()).saveAll(any());
    }
}
