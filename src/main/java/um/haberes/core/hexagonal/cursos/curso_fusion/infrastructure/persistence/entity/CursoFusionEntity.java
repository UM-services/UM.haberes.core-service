package um.haberes.core.hexagonal.cursos.curso_fusion.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "curso_fusion")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CursoFusionEntity extends AuditableEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cursoFusionId = null;

    private Long legajoId = null;

    private int anho = 0;

    private int mes = 0;

    private Integer facultadId = null;

    private Integer geograficaId = null;

    private Integer cargoTipoId = null;

    private Integer designacionTipoId = null;

    private Byte anual = 0;

    private Integer categoriaId = null;
}
