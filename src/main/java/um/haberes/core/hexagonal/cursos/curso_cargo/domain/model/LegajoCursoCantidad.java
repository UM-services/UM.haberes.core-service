package um.haberes.core.hexagonal.cursos.curso_cargo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class LegajoCursoCantidad {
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
