package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity;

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
@Table(name = "vw_novedad_acumulado")
@Immutable
@Getter @Setter @EqualsAndHashCode @ToString @NoArgsConstructor @AllArgsConstructor
public class NovedadAcumuladoEntity {
    @Id
    private String unified = null;
    private Long legajoId = null;
    private Integer anho = null;
    private Integer mes = null;
    private Integer codigoId = null;
    private BigDecimal importe = null;
    private Integer cantidad = null;
}
