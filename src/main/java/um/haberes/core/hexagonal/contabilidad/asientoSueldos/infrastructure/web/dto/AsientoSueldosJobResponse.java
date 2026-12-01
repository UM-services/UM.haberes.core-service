package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AsientoSueldosJobResponse(
        String jobId,
        String estado,
        String etapa,
        Integer anho,
        Integer mes,
        int totalLegajos,
        int procesados,
        int progreso,
        List<ErrorAsientoSueldosResponse> errores,
        String mensaje,
        int intentos,
        LocalDateTime iniciado,
        LocalDateTime finalizado,
        LocalDateTime created,
        LocalDateTime updated) {

    public record ErrorAsientoSueldosResponse(Long legajoId, String mensaje) {
    }
}
