package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity;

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
@Table(name = "vw_cargo_liquidacion_periodo")
@Immutable
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class CargoLiquidacionPeriodoEntity extends AuditableEntity {
    @Id
    private Long cargoLiquidacionId = null;
    private Long legajoId = null;
    private Integer anho = null;
    private Integer mes = null;
    private Integer dependenciaId = null;
    private OffsetDateTime fechaDesde = null;
    private OffsetDateTime fechaHasta = null;
    private Integer categoriaId = null;
    private String categoriaNombre = null;
    private BigDecimal categoriaBasico = null;
    private int jornada = 0;
    private int presentismo = 0;
    private BigDecimal asignacionEspecialPermanente = BigDecimal.ZERO;
    private String situacion = null;
    private Long periodo = null;
}
