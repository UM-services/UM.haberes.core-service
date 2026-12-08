package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.persistence.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "item_detalle", uniqueConstraints = @UniqueConstraint(
        columnNames = {"legajoId", "anho", "mes", "codigoId"}))
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ItemDetalleEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemDetalleId = null;

    @Column(nullable = false)
    private Long legajoId = null;

    @Column(nullable = false)
    private Integer anho = 0;

    @Column(nullable = false)
    private Integer mes = 0;

    @Column(nullable = false)
    private Integer codigoId = 0;

    @Column(nullable = false, precision = 16, scale = 4)
    private BigDecimal cantidad = BigDecimal.ONE;

    @Column(nullable = false, length = 10)
    private String unidad = "U";

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal baseCalculo = BigDecimal.ZERO;

    @Column(precision = 9, scale = 4)
    private BigDecimal porcentaje;

    @Column(nullable = false, length = 30)
    private String origen = "ITEM";

    @Column(nullable = false)
    private Integer orden = 0;

    @Column(length = 200)
    private String observacion = "";
}
