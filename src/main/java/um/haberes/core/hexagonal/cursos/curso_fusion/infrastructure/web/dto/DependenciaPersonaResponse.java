package um.haberes.core.hexagonal.cursos.curso_fusion.infrastructure.web.dto;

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
public class DependenciaPersonaResponse {
    private Integer dependenciaId;
    private String nombre;
    private String acronimo;
    private Integer facultadId;
    private Integer geograficaId;
    private FacultadPersonaResponse facultad;
    private GeograficaPersonaResponse geografica;

    public String getSedeKey() {
        return String.valueOf(facultadId) + "." + geograficaId;
    }
}
