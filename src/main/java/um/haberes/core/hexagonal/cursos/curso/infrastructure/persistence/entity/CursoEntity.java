package um.haberes.core.hexagonal.cursos.curso.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "curso")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CursoEntity extends AuditableEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cursoId = null;

    private String nombre = "";

    private Integer facultadId = null;

    private Integer geograficaId = null;

    private Byte anual = 0;

    private Byte semestre1 = 0;

    private Byte semestre2 = 0;

    private Integer nivelId = null;

    private Byte adicionalCargaHoraria = 0;

    @OneToOne
    @JoinColumn(name = "nivelId", insertable = false, updatable = false)
    private NivelEntity nivel = null;
}
