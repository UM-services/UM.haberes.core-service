package um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.exception;

public class ClaseException extends RuntimeException {
    private static final long serialVersionUID = -7384247627894476254L;
    public ClaseException() { super("Could not find ClaseEntity "); }
    public ClaseException(Integer claseID) { super("Could not find ClaseEntity " + claseID); }
}
