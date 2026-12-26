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
class GetPersonasBySemestreUseCaseImplTest {

    @Mock
    private PersonaRepository personaRepository;
    @Mock
    private LiquidacionPersonaLegajosGateway liquidacionCrossSlice;
    @InjectMocks
    private GetPersonasBySemestreUseCaseImpl useCase;

    // protects=un semestre se traduce al rango de meses correcto y las personas se buscan por los legajos del crossslice; fails_when=usa meses corridos o pierde el segundo semestre; no_claim=no prueba la consulta SQL
    @Test
    void segundoSemestreConsultaMesesSieteADoce() {
        when(liquidacionCrossSlice.legajosLiquidadosEntre(2026, 7, 12)).thenReturn(List.of(1001L));
        List<Persona> personas = List.of(Persona.builder().legajoId(1001L).build());
        when(personaRepository.findAllByLegajoIdsOrderedByLegajoId(List.of(1001L))).thenReturn(personas);

        assertThat(useCase.getPersonasBySemestre(2026, 2)).isSameAs(personas);
        verify(liquidacionCrossSlice).legajosLiquidadosEntre(2026, 7, 12);
    }
}
