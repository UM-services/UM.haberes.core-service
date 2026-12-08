package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.RubroContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.TipoContribucion;
import um.haberes.core.model.AuditableEntity;

import java.math.BigDecimal;

@Entity
@Table(name = "control_contribucion",
        uniqueConstraints = @UniqueConstraint(columnNames = {"anho", "mes", "codigo"}))
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ControlContribucionEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long controlContribucionId = null;

    @Column(nullable = false)
    private Integer anho = 0;

    @Column(nullable = false)
    private Integer mes = 0;

    @Column(nullable = false, length = 10)
    private String codigo = "";

    @Column(nullable = false, length = 100)
    private String nombre = "";

    private Integer baseAfip;

    @Column(nullable = false, precision = 9, scale = 4)
    private BigDecimal tasa = BigDecimal.ZERO;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal importeFijo = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoContribucion tipo = TipoContribucion.LEGAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RubroContribucion rubro = RubroContribucion.OTRO;

    @Column(nullable = false)
    private Integer orden = 0;

    @Column(nullable = false)
    private Byte activo = 1;

    @Column(length = 200)
    private String observacion = "";
}
