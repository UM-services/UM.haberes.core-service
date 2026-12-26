package um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "antiguedad_limite")
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class AntiguedadLimiteEntity extends AuditableEntity {
    @Id
    private int desde = 0;
    private int hasta = 0;
    private int porcentaje = 0;
}
