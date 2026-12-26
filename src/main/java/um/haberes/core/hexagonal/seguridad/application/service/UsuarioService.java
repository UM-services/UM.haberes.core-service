package um.haberes.core.hexagonal.seguridad.application.service;

import java.util.List;
import java.util.Optional;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.seguridad.application.exception.UsuarioException;
import um.haberes.core.hexagonal.seguridad.domain.model.CambiarClaveRequest;
import um.haberes.core.hexagonal.seguridad.domain.model.Usuario;
import um.haberes.core.hexagonal.seguridad.domain.ports.out.UsuarioRepository;
import um.haberes.core.util.Tool;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private static final Byte ADMINISTRADOR = (byte) 1;
    private final UsuarioRepository repository;
    private final AdministradorRolService administradorRolService;

    public List<Usuario> findAll() {
        return repository.findAllByOrderByLegajoIdAsc();
    }

    public Usuario findByLegajoId(Long legajoId) {
        return repository.findByLegajoId(legajoId).orElseThrow(() -> new UsuarioException(legajoId));
    }

    public Usuario updateLastLog(Long legajoId, Long build) {
        return repository.findByLegajoId(legajoId).map(usuario -> repository.save(usuario.toBuilder()
                .lastLog(Tool.hourAbsoluteArgentina()).build(build).build()))
                .orElseThrow(() -> new UsuarioException(legajoId));
    }

    public Boolean isUserValid(Usuario usuario) {
        Optional<Usuario> user_opt = repository.findByLegajoIdAndPassword(usuario.getLegajoId(),
                DigestUtils.sha256Hex(usuario.getPassword()));
        return user_opt.isPresent();
    }

    public void setPassword(Usuario newUsuario) {
        Usuario usuario = repository.findByLegajoId(newUsuario.getLegajoId()).get();
        repository.save(usuario.toBuilder().password(DigestUtils.sha256Hex(newUsuario.getPassword()))
                .build(newUsuario.getBuild()).build());
    }

    public void cambiarClave(CambiarClaveRequest request) {
        if (request.getNewPassword() == null || request.getNewPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("ERROR: Falta CLAVE . . .");
        }
        if (request.getReClaveNueva() != null
                && !request.getNewPassword().trim().equals(request.getReClaveNueva().trim())) {
            throw new IllegalArgumentException("ERROR: Claves NO Coinciden");
        }
        if (request.getCurrentPassword() == null || request.getCurrentPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("ERROR: Falta Clave Anterior");
        }
        Usuario usuario = request.getLegajoId() == null ? null
                : repository.findByLegajoId(request.getLegajoId()).orElse(null);
        if (usuario == null) {
            throw new IllegalArgumentException("ERROR: Usuario NO Encontrado");
        }
        String currentHashed = DigestUtils.sha256Hex(request.getCurrentPassword().trim());
        String dbPassword = usuario.getPassword() != null ? usuario.getPassword().trim() : "";
        if (!currentHashed.equals(dbPassword)) {
            throw new IllegalArgumentException("ERROR: Usuario NO Autenticado");
        }
        String newHashed = DigestUtils.sha256Hex(request.getNewPassword().trim());
        repository.save(usuario.toBuilder().password(newHashed).build());
    }

    @Transactional
    public Usuario setAdministrador(Long legajoId, Integer administrador) {
        if (administrador == null || (administrador != 0 && administrador != 1)) {
            throw new IllegalArgumentException("ERROR: Valor de administrador invalido");
        }
        Usuario usuario = repository.findByLegajoId(legajoId).orElseThrow(() -> new UsuarioException(legajoId));
        Byte nuevoValor = administrador.byteValue();
        if (ADMINISTRADOR.equals(nuevoValor) && usuario.getFacultadId() != null) {
            throw new IllegalArgumentException("ERROR: Usuario con facultad asignada NO puede ser administrador");
        }
        boolean revoca = Byte.valueOf((byte) 0).equals(nuevoValor)
                && ADMINISTRADOR.equals(usuario.getAdministrador());
        if (revoca && repository.countByAdministrador(ADMINISTRADOR) <= 1) {
            throw new IllegalArgumentException("ERROR: Debe quedar al menos un administrador");
        }
        Usuario actualizado = repository.save(usuario.toBuilder().administrador(nuevoValor).build());
        administradorRolService.sincronizar(legajoId, administrador);
        return actualizado;
    }
}
