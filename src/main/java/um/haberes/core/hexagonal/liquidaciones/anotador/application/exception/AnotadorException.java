package um.haberes.core.hexagonal.liquidaciones.anotador.application.exception;

public class AnotadorException extends RuntimeException {
    private static final long serialVersionUID = -132659883714362169L;
    public AnotadorException(Long anotadorId) {
        super("Cannot find AnotadorEntity " + anotadorId);
    }
}
