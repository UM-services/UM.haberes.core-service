package um.haberes.core.hexagonal.liquidaciones.contribucion.application.exception;

public class ContribucionCalculoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ContribucionCalculoException(String message) {
        super(message);
    }
}
