package um.haberes.core.hexagonal.liquidaciones.adicional.application.exception;

import java.text.MessageFormat;

public class AdicionalCursoRangoException extends RuntimeException {
    private static final long serialVersionUID = -2138729640886420324L;
    public AdicionalCursoRangoException(Long adicionalCursoRangoId) {
        super(MessageFormat.format("Cannot find AdicionalCursoRangoEntity {}", adicionalCursoRangoId));
    }
}
