package um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "actividad", uniqueConstraints = {@UniqueConstraint(columnNames = {"legajoId", "anho", "mes"})})
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class ActividadEntity extends AuditableEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long actividadId = null;
    private Long legajoId = null;
    private int anho = 0;
    private int mes = 0;
    private Byte docente = 0;
    private Byte otras = 0;
    private Byte clases = 0;
    private Integer dependenciaId = null;
}
