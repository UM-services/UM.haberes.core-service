package um.haberes.core.hexagonal.cursos.curso_fusion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CursoResumen {
    private Long cursoId;
    @Builder.Default
    private String nombre = "";
    private Integer facultadId;
    private Integer geograficaId;
    @Builder.Default
    private Byte anual = 0;
    @Builder.Default
    private Byte semestre1 = 0;
    @Builder.Default
    private Byte semestre2 = 0;
    private Integer nivelId;
    @Builder.Default
    private Byte adicionalCargaHoraria = 0;
    private FacultadResumen facultad;
    private GeograficaResumen geografica;
}
