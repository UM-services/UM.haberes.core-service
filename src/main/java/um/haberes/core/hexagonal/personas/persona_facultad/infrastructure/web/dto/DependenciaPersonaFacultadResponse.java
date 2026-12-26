package um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.web.dto;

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
public class DependenciaPersonaFacultadResponse {
    private Integer dependenciaId;
    private String nombre;
    private String acronimo;
    private Integer facultadId;
    private Integer geograficaId;
    private FacultadPersonaFacultadResponse facultad;
    private GeograficaPersonaFacultadResponse geografica;

    public String getSedeKey() {
        return String.valueOf(facultadId) + "." + geograficaId;
    }
}
