package um.haberes.core.hexagonal.configuracion.empresa.application.exception;

public class EmpresaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EmpresaException(String message) {
        super(message);
    }

    public EmpresaException(Long empresaId) {
        super("No se encontró la empresa " + empresaId);
    }
}
