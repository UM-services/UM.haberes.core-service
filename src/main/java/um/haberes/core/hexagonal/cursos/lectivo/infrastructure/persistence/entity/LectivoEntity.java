package um.haberes.core.hexagonal.cursos.lectivo.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "lectivo")
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class LectivoEntity extends AuditableEntity {
    @Id
    private Integer lectivoId = null;
    private String nombre = "";
    private OffsetDateTime fechaInicio = null;
    private OffsetDateTime fechaFinal = null;
    private Integer reducido = null;
}
