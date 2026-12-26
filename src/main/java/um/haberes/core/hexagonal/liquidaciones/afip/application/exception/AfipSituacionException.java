package um.haberes.core.hexagonal.liquidaciones.afip.application.exception;

public class AfipSituacionException extends RuntimeException {
    public AfipSituacionException(Integer afipSituacionId) {
        super("Cannot find AfipSituacionId=" + afipSituacionId);
    }
}
