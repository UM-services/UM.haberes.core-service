package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.persistence.entity;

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
@Table(name = "afip_situacion")
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class AfipSituacionEntity extends AuditableEntity {
    @Id
    private int afipSituacionId = 0;
    private String descripcion = "";
}
