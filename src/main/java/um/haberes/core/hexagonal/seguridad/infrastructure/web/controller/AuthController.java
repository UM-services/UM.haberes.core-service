package um.haberes.core.hexagonal.seguridad.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.haberes.core.hexagonal.seguridad.infrastructure.security.TokenService;
import um.haberes.core.hexagonal.seguridad.infrastructure.web.dto.AuthRequest;
import um.haberes.core.hexagonal.seguridad.infrastructure.web.dto.AuthResponse;
import um.haberes.core.hexagonal.seguridad.infrastructure.web.dto.PreLoginResponse;
import um.haberes.core.hexagonal.seguridad.domain.ports.out.PersonaAuthGateway;
import um.haberes.core.hexagonal.seguridad.domain.ports.out.UsuarioAuthGateway;
import um.haberes.core.hexagonal.seguridad.domain.model.UsuarioAuthView;

@RestController
@RequestMapping("/api/haberes/core/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final long BUILD_DEFAULT = 1L;

    private final UsuarioAuthGateway usuarioAuthCrossSlice;
    private final PersonaAuthGateway personaAuthGateway;
    private final TokenService tokenService;

    /**
     * Datos mínimos para la pantalla de login (nombre y flags). Endpoint público
     * excluido del filtro de token: no devuelve documento, CUIL, facultad,
     * permisos ni el hash de la clave.
     */
    @GetMapping("/legajo/{legajoId}")
    public ResponseEntity<PreLoginResponse> datosLegajo(@PathVariable Long legajoId) {
        var persona = personaAuthGateway.porLegajo(legajoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Legajo NO encontrado"));
        UsuarioAuthView usuario = usuarioAuthCrossSlice.porLegajoId(legajoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario NO encontrado"));
        String apellidoNombre = (persona.apellido() + ", " + persona.nombre()).trim();
        return ResponseEntity.ok(PreLoginResponse.builder()
                .legajoId(legajoId)
                .apellidoNombre(apellidoNombre)
                .habilitado(usuario.usuarioId() != null)
                .primerIngreso(usuario.primerIngreso())
                .build());
    }

    /**
     * Login de Haberes: valida legajo + clave con la misma lógica que
     * `PUT /usuario/isuservalid`, actualiza last_log y emite el token firmado.
     * Endpoint público (el filtro de autenticación lo excluye).
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        if (request == null || request.getLegajoId() == null
                || request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "legajoId y password son obligatorios");
        }
        if (!usuarioAuthCrossSlice.passwordValida(request.getLegajoId(), request.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario NO Autenticado");
        }

        UsuarioAuthView usuario = usuarioAuthCrossSlice.porLegajoId(request.getLegajoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario NO Autenticado"));
        if (usuario.usuarioId() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario NO HABILITADO");
        }
        usuarioAuthCrossSlice.actualizarUltimoAcceso(usuario.legajoId(),
                request.getBuild() == null ? BUILD_DEFAULT : request.getBuild());

        TokenService.Token token = tokenService.emitir(usuario.legajoId());
        return ResponseEntity.ok(AuthResponse.builder()
                .token(token.token())
                .expiresAt(token.expira())
                .legajoId(usuario.legajoId())
                .administrador(usuario.administrador())
                .build());
    }
}
