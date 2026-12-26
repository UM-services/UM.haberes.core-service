package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception;

public class TotalSalidaException extends RuntimeException {
    private static final long serialVersionUID = 4982296773847324000L;
    public TotalSalidaException() { super("Cannot find TotalSalida"); }
    public TotalSalidaException(Integer anho, Integer mes) { super("Cannot find TotalSalida " + mes + "/" + anho); }
}
