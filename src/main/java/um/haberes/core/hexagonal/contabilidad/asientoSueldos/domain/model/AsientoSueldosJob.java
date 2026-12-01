package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Job persistente de generación de imputaciones individuales de un período. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AsientoSueldosJob {

    private String jobId;

    private EstadoAsientoSueldosJob estado;

    private EtapaAsientoSueldosJob etapa;

    private Integer anho;

    private Integer mes;

    private int totalLegajos;

    private int procesados;

    private String erroresJson;

    private String mensaje;

    private int intentos;

    private Long usuarioId;

    private String usuarioLogin;

    private LocalDateTime heartbeat;

    private LocalDateTime iniciado;

    private LocalDateTime finalizado;

    private LocalDateTime created;

    private LocalDateTime updated;

    public int progreso() {
        if (totalLegajos <= 0) {
            return 0;
        }
        return Math.min(100, (int) Math.round(procesados * 100.0 / totalLegajos));
    }
}
