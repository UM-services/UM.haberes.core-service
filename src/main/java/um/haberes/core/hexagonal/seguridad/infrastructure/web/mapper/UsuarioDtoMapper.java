package um.haberes.core.hexagonal.seguridad.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.haberes.core.hexagonal.seguridad.domain.model.Usuario;
import um.haberes.core.hexagonal.seguridad.infrastructure.web.dto.UsuarioResumenResponse;
import um.haberes.core.hexagonal.seguridad.infrastructure.web.dto.UsuarioResponse;

@Component
public class UsuarioDtoMapper {
    public UsuarioResponse toResponse(Usuario usuario) {
        if (usuario == null) return null;
        return UsuarioResponse.builder().legajoId(usuario.getLegajoId()).password(usuario.getPassword())
                .lastLog(usuario.getLastLog()).build(usuario.getBuild()).usuarioId(usuario.getUsuarioId())
                .facultadId(usuario.getFacultadId()).administrador(usuario.getAdministrador())
                .created(usuario.getCreated()).updated(usuario.getUpdated()).build();
    }

    public UsuarioResumenResponse toResumen(Usuario usuario) {
        if (usuario == null) return null;
        return UsuarioResumenResponse.builder().legajoId(usuario.getLegajoId())
                .usuarioId(usuario.getUsuarioId()).facultadId(usuario.getFacultadId())
                .administrador(usuario.getAdministrador()).build();
    }
}
