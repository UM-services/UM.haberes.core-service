package um.haberes.core.hexagonal.liquidaciones.legajo_banco.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "legajo_banco", uniqueConstraints = {@UniqueConstraint(columnNames = {"legajoId", "anho", "mes", "cbu"})})
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class LegajoBancoEntity extends AuditableEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long legajoBancoId = null;
    private Long legajoId = null;
    private int anho = 0;
    private int mes = 0;
    private String cbu = "";
    private BigDecimal fijo = BigDecimal.ZERO;
    private BigDecimal porcentaje = BigDecimal.ZERO;
    private Byte resto = 0;
    private BigDecimal acreditado = null;
}
