package um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.entity;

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
@Table(name = "designacion")
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class DesignacionEntity extends AuditableEntity {
    @Id
    private Integer categoriaId = null;
    private Integer designacionTipoId = null;
    private Integer cargoTipoId = null;
    private Byte anual = 0;
    private Byte semestral = 0;
    private Byte aCargo = 0;
}
