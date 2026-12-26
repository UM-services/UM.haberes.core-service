package um.haberes.core.hexagonal.liquidaciones.novedad.application.exception;

import java.util.List;

import um.haberes.core.util.transfer.ErrorPlanilla;

/**
 * La planilla de novedades contiene celdas inválidas y no se cargó ninguna fila.
 */
public class PlanillaInvalidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final List<ErrorPlanilla> errores;

    public PlanillaInvalidaException(List<ErrorPlanilla> errores) {
        super("La planilla tiene " + errores.size()
                + (errores.size() == 1 ? " error bloqueante" : " errores bloqueantes")
                + "; no se cargó ninguna novedad.");
        this.errores = List.copyOf(errores);
    }

    public List<ErrorPlanilla> getErrores() {
        return errores;
    }
}
