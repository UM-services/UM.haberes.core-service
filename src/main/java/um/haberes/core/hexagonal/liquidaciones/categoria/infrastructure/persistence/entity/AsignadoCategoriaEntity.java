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

@Entity
@Table(name = "vw_asignado_categoria")
@Immutable
@Getter @Setter @EqualsAndHashCode @ToString @NoArgsConstructor @AllArgsConstructor
public class AsignadoCategoriaEntity {
    @Id
    private String uniqueId = null;
    private Long legajoId = null;
    private Integer dependenciaId = null;
    private Integer categoriaId = null;
    private Long periodoDesde = null;
    private Long periodoHasta = null;
    private BigDecimal basicoDesde = BigDecimal.ZERO;
    private BigDecimal basicoHasta = BigDecimal.ZERO;
}
