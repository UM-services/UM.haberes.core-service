package um.haberes.core.hexagonal.seguridad.domain.model;

public record UsuarioAuthView(Long usuarioId, Long legajoId, boolean administrador, boolean primerIngreso) {
}
