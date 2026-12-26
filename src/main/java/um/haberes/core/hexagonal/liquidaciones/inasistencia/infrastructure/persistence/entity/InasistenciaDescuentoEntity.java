package um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "inasistencia_descuento", uniqueConstraints = {@UniqueConstraint(columnNames = {"facultadId", "geograficaId", "desde"})})
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class InasistenciaDescuentoEntity extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long inasistenciaDescuentoId = null;
    private Integer facultadId = null;
    private Integer geograficaId = null;
    private int desde = 0;
    private int hasta = 0;
    private int porcentaje = 0;
}
