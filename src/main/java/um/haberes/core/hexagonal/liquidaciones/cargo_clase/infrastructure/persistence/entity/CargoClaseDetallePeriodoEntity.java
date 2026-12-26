package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Immutable;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "vw_cargo_clase_detalle_periodo")
@Immutable
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class CargoClaseDetallePeriodoEntity extends AuditableEntity {
    @Id private Long cargoClaseDetalleId = null;
    private Long legajoId = null;
    private Integer anho = null;
    private Integer mes = null;
    private Long cargoClaseId = null;
    private Integer dependenciaId = null;
    private Integer facultadId = null;
    private Integer geograficaId = null;
    private Integer horas = null;
    private BigDecimal valorHora = null;
    private Long cargoClasePeriodoId = null;
    private Byte liquidado = null;
    private Long periodo = null;
}
