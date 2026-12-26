package um.haberes.core.hexagonal.cursos.curso_desarraigo.infrastructure.persistence.entity;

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
@Table(name = "curso_desarraigo")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CursoDesarraigoEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cursoDesarraigoId = null;

    private Long legajoId = null;

    private int anho = 0;

    private Integer mes = null;

    private Long cursoId = null;

    private Integer geograficaId = null;

    private BigDecimal importe = BigDecimal.ZERO;

    private Integer version = null;
}
