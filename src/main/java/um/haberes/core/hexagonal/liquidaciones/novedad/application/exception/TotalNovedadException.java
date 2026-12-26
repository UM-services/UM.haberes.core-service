package um.haberes.core.hexagonal.liquidaciones.novedad.application.exception;

public class TotalNovedadException extends RuntimeException {
    public TotalNovedadException(Integer anho, Integer mes, Integer codigoId) {
        super("Cannot found TotalNovedad " + anho + "/" + mes + "/" + codigoId);
    }
}
