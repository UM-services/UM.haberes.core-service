package um.haberes.core.hexagonal.personas.persona_facultad.domain.model;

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
public class PersonaFacultad {

    private Long personaFacultadId;

    private Long legajoId;

    private Integer facultadId;

    private PersonaResumen persona;

    private FacultadResumen facultad;
}
