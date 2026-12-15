package um.haberes.core.util.transfer;

import java.util.List;

/**
 * Respuesta HTTP 422 cuando la planilla de novedades tiene errores bloqueantes.
 */
public record PlanillaErroresResponse(
        String message,
        int totalErrores,
        List<ErrorPlanilla> errores) {
}
