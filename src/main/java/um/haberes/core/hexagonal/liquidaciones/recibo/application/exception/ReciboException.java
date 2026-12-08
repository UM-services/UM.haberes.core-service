package um.haberes.core.hexagonal.liquidaciones.recibo.application.exception;

public class ReciboException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ReciboException(String message) {
        super(message);
    }
}
