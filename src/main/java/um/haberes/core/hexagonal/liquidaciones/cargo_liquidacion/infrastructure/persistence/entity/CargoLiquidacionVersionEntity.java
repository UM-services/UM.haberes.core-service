package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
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
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "cargo_liquidacion_version")
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class CargoLiquidacionVersionEntity extends AuditableEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cargoLiquidacionVersionId = null;
    private Long legajoId = null;
    private Integer anho = null;
    private Integer mes = null;
    private Integer version = 0;
    private Integer dependenciaId = null;
    private OffsetDateTime fechaDesde = null;
    private OffsetDateTime fechaHasta = null;
    private Integer categoriaId = null;
    private BigDecimal basico = BigDecimal.ZERO;
    private BigDecimal estadoDocente = BigDecimal.ZERO;
    private BigDecimal horasJornada = BigDecimal.ZERO;
    private int jornada = 0;
    private int presentismo = 0;
    private String situacion = null;
}
