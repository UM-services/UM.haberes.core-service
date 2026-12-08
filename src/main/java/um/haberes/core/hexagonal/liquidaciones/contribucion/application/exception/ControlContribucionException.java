package um.haberes.core.hexagonal.liquidaciones.contribucion.application.exception;

public class ControlContribucionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ControlContribucionException(String message) {
        super(message);
    }
}
