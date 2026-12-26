package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.entity;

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
@Table(name = "categoria_periodo", uniqueConstraints = {@UniqueConstraint(columnNames = {"categoriaId", "anho", "mes"})})
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class CategoriaPeriodoEntity extends AuditableEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long categoriaPeriodoId = null;
    private Integer categoriaId = null;
    private int anho = 0;
    private int mes = 0;
    private String nombre = "";
    private BigDecimal basico = BigDecimal.ZERO;
    private Byte docente = 0;
    private Byte noDocente = 0;
    private Byte liquidaPorHora = 0;
    private BigDecimal estadoDocente = BigDecimal.ZERO;
    private BigDecimal puntos = BigDecimal.ZERO;
    private Byte etecHoras = 0;
}
