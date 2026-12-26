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
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "clase")
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class ClaseEntity extends AuditableEntity {
    @Id private Integer claseId = null;
    private String nombre = "";
    private BigDecimal valorHora = BigDecimal.ZERO;
}
