package um.haberes.core.hexagonal.liquidaciones.control.application.exception;

public class ControlYaExisteException extends RuntimeException {
    public ControlYaExisteException(Integer anho, Integer mes) {
        super("Ya existen datos de control para " + anho + "/" + mes);
    }
}
