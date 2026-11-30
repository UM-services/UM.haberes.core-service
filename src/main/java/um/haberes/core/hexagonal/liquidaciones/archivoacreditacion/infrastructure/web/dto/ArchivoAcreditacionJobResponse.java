package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArchivoAcreditacionJobResponse {

    private String jobId;

    private String banco;

    private String estado;

    private String etapa;

    private Integer anho;

    private Integer mes;

    private LocalDate fechaPago;

    private Integer numEnvio;

    private String salida;

    private Integer dependenciaId;

    private Integer codigoId;

    private boolean cci;

    private boolean completo;

    private int totalLegajos;

    private int procesados;

    private int progreso;

    private Integer cantidad;

    private BigDecimal total;

    private String nombreArchivo;

    private String hashSha256;

    private String mensaje;

    private boolean contenidoDisponible;

    private LocalDateTime iniciado;

    private LocalDateTime finalizado;

    private LocalDateTime created;
}
