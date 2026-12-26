package um.haberes.core.hexagonal.liquidaciones.legajo_control.application.exception;

public class LegajoControlException extends RuntimeException {
    private static final long serialVersionUID = 1297421996138023694L;
    public LegajoControlException(Long legajoId, Integer anho, Integer mes) {
        super(String.format("Cannot find LegajoControlEntity %d/%d/%d", legajoId, anho, mes));
    }
    public LegajoControlException(Long legajocontrolId) {
        super(String.format("Cannot find LegajoControlEntity %d", legajocontrolId));
    }
}
