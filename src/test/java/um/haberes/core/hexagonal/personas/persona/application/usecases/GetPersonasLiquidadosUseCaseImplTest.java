package um.haberes.core.hexagonal.personas.persona.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.personas.persona.domain.ports.out.LiquidacionPersonaLegajosGateway;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.PersonaRepository;

@ExtendWith(MockitoExtension.class)
class GetPersonasLiquidadosUseCaseImplTest {

    @Mock
    private PersonaRepository personaRepository;
    @Mock
    private LiquidacionPersonaLegajosGateway liquidacionCrossSlice;
    @InjectMocks
    private GetPersonasLiquidadosUseCaseImpl useCase;

    // protects=resuelve los legajos liquidados por la vista crossslice y devuelve las personas en el orden del repositorio; fails_when=consulta otra fuente o pierde el orden; no_claim=no prueba la consulta SQL
    @Test
    void usaLosLegajosLiquidadosDelCrossSlice() {
        when(liquidacionCrossSlice.legajosLiquidados(2026, 11)).thenReturn(List.of(1002L, 1001L));
        List<Persona> personas = List.of(Persona.builder().legajoId(1002L).build(), Persona.builder().legajoId(1001L).build());
        when(personaRepository.findAllByLegajoIdsOrderedByNombre(List.of(1002L, 1001L))).thenReturn(personas);

        assertThat(useCase.getPersonasLiquidados(2026, 11)).isSameAs(personas);
        verify(liquidacionCrossSlice).legajosLiquidados(2026, 11);
    }
}
