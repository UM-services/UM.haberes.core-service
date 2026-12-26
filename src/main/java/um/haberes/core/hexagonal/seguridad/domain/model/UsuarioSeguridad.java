package um.haberes.core.hexagonal.seguridad.domain.model;

/** Resumen de identidad/rol global del usuario legacy usado por seguridad. */
public record UsuarioSeguridad(Long legajoId, boolean administrador) {
}
