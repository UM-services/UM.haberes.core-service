package um.haberes.core.hexagonal.personas.persona.application.usecases;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.personas.persona.application.exception.PersonaException;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.UpdatePersonaUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarcarPersonaNoLiquidaUseCaseImplTest {

    private static final Long LEGAJO = 100L;

    @Mock
    private GetPersonaByLegajoUseCase getPersonaByLegajoUseCase;

    @Mock
    private UpdatePersonaUseCase updatePersonaUseCase;

    @InjectMocks
    private MarcarPersonaNoLiquidaUseCaseImpl useCase;

    @Test
    void marcaNoLiquidaYActualizaLaPersona() {
        Persona persona = Persona.builder().legajoId(LEGAJO).liquida("S").build();
        when(getPersonaByLegajoUseCase.getPersonaByLegajo(LEGAJO)).thenReturn(Optional.of(persona));
        when(updatePersonaUseCase.updatePersona(LEGAJO, persona)).thenReturn(Optional.of(persona));

        useCase.marcarNoLiquida(LEGAJO);

        assertThat(persona.getLiquida()).isEqualTo("N");
        verify(updatePersonaUseCase).updatePersona(LEGAJO, persona);
    }

    @Test
    void noActualizaSiYaEstabaNoLiquida() {
        Persona persona = Persona.builder().legajoId(LEGAJO).liquida("N").build();
        when(getPersonaByLegajoUseCase.getPersonaByLegajo(LEGAJO)).thenReturn(Optional.of(persona));

        useCase.marcarNoLiquida(LEGAJO);

        verify(updatePersonaUseCase, never()).updatePersona(LEGAJO, persona);
    }

    @Test
    void fallaSiLaPersonaNoExiste() {
        when(getPersonaByLegajoUseCase.getPersonaByLegajo(LEGAJO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.marcarNoLiquida(LEGAJO))
                .isInstanceOf(PersonaException.class);
    }
}
