package um.haberes.core.hexagonal.liquidaciones.antiguedad.application.exception;

public class AntiguedadLimiteException extends RuntimeException {
    private static final long serialVersionUID = 315932932978600412L;
    public AntiguedadLimiteException(Integer meses_docentes) {
        super("Cannot find AntiguedadLimiteEntity " + meses_docentes);
    }
}
