package um.haberes.core.hexagonal.seguridad.application.exception;

public class UsuarioException extends RuntimeException {
    private static final long serialVersionUID = -7193939140059073431L;
    public UsuarioException(Long legajoId) {
        super("Cannot find UsuarioEntity " + legajoId);
    }
}
