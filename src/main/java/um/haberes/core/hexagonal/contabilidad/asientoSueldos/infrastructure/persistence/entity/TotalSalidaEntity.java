package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity;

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
@Table(name = "vw_total_salida")
@Immutable
@Getter @Setter @EqualsAndHashCode @ToString @NoArgsConstructor @AllArgsConstructor
public class TotalSalidaEntity {
    @Id
    private String uniqueId = null;
    private Integer anho = null;
    private Integer mes = null;
    private BigDecimal totalRemunerativo = BigDecimal.ZERO;
    private BigDecimal totalNoRemunerativo = BigDecimal.ZERO;
    private BigDecimal totalDeduccion = BigDecimal.ZERO;
    private BigDecimal totalNeto = BigDecimal.ZERO;
}
