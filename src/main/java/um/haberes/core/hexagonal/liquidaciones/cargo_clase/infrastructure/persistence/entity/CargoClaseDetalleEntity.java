package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "cargo_clase_detalle", uniqueConstraints = {@UniqueConstraint(columnNames = {"cargoClasePeriodoId", "anho", "mes"})})
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class CargoClaseDetalleEntity extends AuditableEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cargoClaseDetalleId = null;
    private Long legajoId = null;
    private Integer anho = 0;
    private Integer mes = 0;
    private Long cargoClaseId = null;
    private Integer dependenciaId = null;
    private Integer facultadId = null;
    private Integer geograficaId = null;
    private int horas = 0;
    private BigDecimal valorHora = BigDecimal.ZERO;
    private Byte aplicaAdicional = 0;
    private Long cargoClasePeriodoId = null;
    private Byte liquidado = 0;
}
