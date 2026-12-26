package um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.entity;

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
@Table(name = "curso_cargo", uniqueConstraints = {@UniqueConstraint(columnNames = {"cursoId", "anho", "mes", "cargoTipoId", "legajoId"})})
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CursoCargoEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cursoCargoId = null;

    private Long cursoId = null;

    private int anho = 0;

    private int mes = 0;

    private Integer cargoTipoId = null;

    private Long legajoId = null;

    private BigDecimal horasSemanales = BigDecimal.ZERO;

    private BigDecimal horasTotales = BigDecimal.ZERO;

    private Integer designacionTipoId = null;

    private Integer categoriaId = null;

    private Byte desarraigo = 0;

    private Long cursoCargoNovedadId = null;
}
