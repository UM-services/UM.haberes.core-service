package um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.infrastructure.persistence.entity;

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
@Table(name = "modo_liquidacion")
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class ModoLiquidacionEntity extends AuditableEntity {
    @Id
    private Integer modoLiquidacionId = null;
    private String descripcion = "";
}
