package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Job persistente de generación masiva de un archivo de acreditación. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArchivoAcreditacionJob {

    private String jobId;

    private BancoArchivoAcreditacion banco;

    private EstadoArchivoAcreditacionJob estado;

    private EtapaArchivoAcreditacionJob etapa;

    private Integer anho;

    private Integer mes;

    private LocalDate fechaPago;

    private Integer numEnvio;

    private String salida;

    private Integer dependenciaId;

    private Integer codigoId;

    private boolean cci;

    /** true sólo si salida T, sin dependencia y sin código. */
    private boolean completo;

    private int totalLegajos;

    private int procesados;

    private Integer cantidad;

    private BigDecimal total;

    private String nombreArchivo;

    private String hashSha256;

    private String rechazosJson;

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
