package um.haberes.core.hexagonal.seguridad.infrastructure.web.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import um.haberes.core.hexagonal.seguridad.domain.model.PersonaAuthView;
import um.haberes.core.hexagonal.seguridad.domain.ports.out.PersonaAuthGateway;
import um.haberes.core.hexagonal.seguridad.infrastructure.security.TokenService;
import um.haberes.core.hexagonal.seguridad.domain.ports.out.UsuarioAuthGateway;
import um.haberes.core.hexagonal.seguridad.domain.model.UsuarioAuthView;
import um.haberes.core.hexagonal.seguridad.infrastructure.web.dto.PreLoginResponse;

class AuthControllerTest {

    private final UsuarioAuthGateway usuarioAuthCrossSlice = mock(UsuarioAuthGateway.class);
    private final PersonaAuthGateway personaAuthGateway = mock(PersonaAuthGateway.class);
    private final TokenService tokenService = mock(TokenService.class);
    private final AuthController controller = new AuthController(usuarioAuthCrossSlice, personaAuthGateway, tokenService);

    // protects=el pre-login arma apellido y nombre desde la vista cross-slice y conserva los flags de usuario; fails_when=se pierde el nombre, cambia el flag o se usa otra persona; no_claim=no prueba el login
    @Test
    void datosLegajoUsaLaVistaCrossSliceYLosFlagsDeUsuario() {
        when(personaAuthGateway.porLegajo(1001L)).thenReturn(Optional.of(
                new PersonaAuthView(1001L, "Perez", "Ana")));
        when(usuarioAuthCrossSlice.porLegajoId(1001L)).thenReturn(Optional.of(
                new UsuarioAuthView(5L, 1001L, false, false)));

        ResponseEntity<PreLoginResponse> response = controller.datosLegajo(1001L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getApellidoNombre()).isEqualTo("Perez, Ana");
        assertThat(response.getBody().isHabilitado()).isTrue();
        assertThat(response.getBody().isPrimerIngreso()).isFalse();
    }

    // protects=un legajo sin persona responde 404 y no consulta usuario; fails_when=devuelve 200/500 o continúa con null; no_claim=no prueba el login
    @Test
    void datosLegajoSinPersonaDevuelve404() {
        when(personaAuthGateway.porLegajo(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.datosLegajo(999L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
