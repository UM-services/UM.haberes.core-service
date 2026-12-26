package um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "vw_legajo_curso_cantidad")
@Immutable
@Getter @Setter @EqualsAndHashCode @ToString @NoArgsConstructor @AllArgsConstructor
public class LegajoCursoCantidadEntity {
    @Id
    private String uniqueId = null;
    private Integer anho = null;
    private Integer mes = null;
    private Long legajoId = null;
    private Integer facultadId = null;
    private Integer geograficaId = null;
    private Integer anuales = null;
    private Integer semestre1 = null;
    private Integer semestre2 = null;
}
