package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model;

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
public class DependenciaResumen {
    private Integer dependenciaId;
    @Builder.Default
    private String nombre = "";
    @Builder.Default
    private String acronimo = "";
    private Integer facultadId;
    private Integer geograficaId;
    private FacultadResumen facultad;
    private GeograficaResumen geografica;

    public String getSedeKey() {
        return String.valueOf(facultadId) + "." + geograficaId;
    }
}
