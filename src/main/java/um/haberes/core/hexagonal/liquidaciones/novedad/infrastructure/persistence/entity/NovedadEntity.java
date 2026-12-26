package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

import java.math.BigDecimal;

@Entity
@Table(name = "novedad", uniqueConstraints = {@UniqueConstraint(columnNames = {"legajoId", "anho", "mes", "codigoId", "dependenciaId"})})
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class NovedadEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long novedadId = null;

    private Long legajoId = null;

    private int anho = 0;

    private int mes = 0;

    private Integer codigoId = null;

    private Integer dependenciaId = null;

    private BigDecimal importe = BigDecimal.ZERO;

    @Column(name = "`value`")
    private String value = "";

    private String observaciones = null;

    private Byte importado = 0;

    private Long novedadUploadId = null;

}
