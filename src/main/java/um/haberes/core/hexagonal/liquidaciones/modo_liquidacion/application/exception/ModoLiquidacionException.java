package um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.application.exception;

public class ModoLiquidacionException extends RuntimeException {
    public ModoLiquidacionException(Integer modoLiquidacionId) {
        super("Cannot find ModoLiquidacionEntity modoLiquidacionId=" + modoLiquidacionId);
    }
}
