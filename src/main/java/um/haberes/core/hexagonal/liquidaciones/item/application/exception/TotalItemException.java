package um.haberes.core.hexagonal.liquidaciones.item.application.exception;

public class TotalItemException extends RuntimeException {
    public TotalItemException(Integer anho, Integer mes, Integer codigoId) {
        super("Cannot found TotalItem " + anho + "/" + mes + "/" + codigoId);
    }
}
