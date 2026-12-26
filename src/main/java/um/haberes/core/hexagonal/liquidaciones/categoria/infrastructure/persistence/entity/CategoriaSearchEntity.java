package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.entity;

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
import org.hibernate.annotations.Immutable;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "vw_categoria_search")
@Immutable
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class CategoriaSearchEntity extends AuditableEntity {
    @Id
    private Integer categoriaId = null;
    private String nombre = null;
    private BigDecimal basico = null;
    private String search = null;
}
