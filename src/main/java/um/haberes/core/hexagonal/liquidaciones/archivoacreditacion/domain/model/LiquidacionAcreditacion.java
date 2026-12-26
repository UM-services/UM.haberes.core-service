package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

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
public class LiquidacionAcreditacion {
    private Long liquidacionId;
    private Long legajoId;
    private Integer anho;
    private Integer mes;
    private OffsetDateTime fechaLiquidacion;
    private OffsetDateTime fechaAcreditacion;
    private Integer dependenciaId;
    private String salida;
    private BigDecimal totalRemunerativo;
    private BigDecimal totalNoRemunerativo;
    private BigDecimal totalDeduccion;
    private BigDecimal totalNeto;
    private Byte bloqueado;
    private Integer estado;
    private String liquida;
}
