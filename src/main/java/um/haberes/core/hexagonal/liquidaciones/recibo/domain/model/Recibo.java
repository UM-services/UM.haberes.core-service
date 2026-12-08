package um.haberes.core.hexagonal.liquidaciones.recibo.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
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
public class Recibo {

    private Long reciboId;
    private String numero;
    private Integer secuencia;
    private Long legajoId;
    private Integer anho;
    private Integer mes;
    private String tipo;
    private String estado;
    private OffsetDateTime fechaEmision;
    private String hashContenido;
    private String codigoVerificacion;
    private String contenidoJson;
    private BigDecimal totalRemunerativo;
    private BigDecimal totalNoRemunerativo;
    private BigDecimal totalDeduccion;
    private BigDecimal totalNeto;
    private BigDecimal totalContribuciones;
    private LocalDateTime created;
    private LocalDateTime updated;
}
