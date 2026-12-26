package um.haberes.core.hexagonal.seguridad.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.seguridad.domain.model.UsuarioSeguridad;

/** Puerto de lectura del usuario legacy para el dominio de seguridad. */
public interface UsuarioSeguridadRepository {

    Optional<UsuarioSeguridad> findByLegajoId(Long legajoId);
}
