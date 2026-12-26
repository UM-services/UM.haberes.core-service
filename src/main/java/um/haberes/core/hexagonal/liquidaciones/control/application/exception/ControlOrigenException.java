package um.haberes.core.hexagonal.liquidaciones.control.application.exception;

public class ControlOrigenException extends RuntimeException {
    public ControlOrigenException(Integer anho, Integer mes) {
        super("No existen datos de control para el período anterior " + anho + "/" + mes);
    }
}
