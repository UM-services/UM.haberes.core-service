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
@Table(name = "legajo_inasistencia", uniqueConstraints = {@UniqueConstraint(columnNames = {"legajoId", "anho", "mes", "facultadId", "geograficaId"})})
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class LegajoInasistenciaEntity extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long legajoInasistenciaId = null;
    private Long legajoId = null;
    private int anho = 0;
    private int mes = 0;
    private Integer facultadId = null;
    private Integer geograficaId = null;
    private int cantidadInasistencias = 0;
}
