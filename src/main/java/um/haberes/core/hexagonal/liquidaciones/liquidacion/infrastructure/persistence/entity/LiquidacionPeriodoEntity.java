package um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Immutable;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "vw_liquidacion_periodo")
@Immutable
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class LiquidacionPeriodoEntity extends AuditableEntity {
    @Id
    private Long liquidacionId = null;
    private Long legajoId = null;
    private int anho = 0;
    private int mes = 0;
    private OffsetDateTime fechaLiquidacion = null;
    private Integer dependenciaId = null;
    private String salida = null;
    private BigDecimal totalRemunerativo = BigDecimal.ZERO;
    private BigDecimal totalNoRemunerativo = BigDecimal.ZERO;
    private BigDecimal totalDeduccion = BigDecimal.ZERO;
    private BigDecimal totalNeto = BigDecimal.ZERO;
    private Byte bloqueado = 0;
    private Long periodo = null;
}
