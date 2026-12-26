package um.haberes.core.hexagonal.liquidaciones.codigo.application.exception;

public class AfipConceptoSueldoException extends RuntimeException {
    public AfipConceptoSueldoException(Long afipConceptoSueldoId) {
        super("Cannot find AfipConceptoSueldoEntity -> " + afipConceptoSueldoId);
    }
}
