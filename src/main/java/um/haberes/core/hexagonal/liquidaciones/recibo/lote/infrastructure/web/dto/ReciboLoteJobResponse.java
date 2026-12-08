package um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.dto;

import java.time.LocalDateTime;

public record ReciboLoteJobResponse(String jobId, Integer anho, Integer mes, String tipo,
                                    String estado, Integer total, Integer procesados,
                                    Integer emitidos, Integer errores, LocalDateTime iniciado,
                                    LocalDateTime finalizado) {
}
