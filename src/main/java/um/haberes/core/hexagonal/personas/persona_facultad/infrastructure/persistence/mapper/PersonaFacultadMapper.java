package um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.PersonaFacultad;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.ports.out.PersonaFacultadFacultadGateway;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.ports.out.PersonaFacultadPersonaGateway;
import um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.persistence.entity.PersonaFacultadEntity;

@Component
@RequiredArgsConstructor
public class PersonaFacultadMapper {

    private final PersonaFacultadPersonaGateway personaGateway;
    private final PersonaFacultadFacultadGateway facultadGateway;

    public PersonaFacultadEntity toEntity(PersonaFacultad domain) {
        if (domain == null) {
            return null;
        }
        return PersonaFacultadEntity.builder()
                .personaFacultadId(domain.getPersonaFacultadId())
                .legajoId(domain.getLegajoId())
                .facultadId(domain.getFacultadId())
                .build();
    }

    public PersonaFacultad toDomain(PersonaFacultadEntity entity) {
        if (entity == null) {
            return null;
        }
        return PersonaFacultad.builder()
                .personaFacultadId(entity.getPersonaFacultadId())
                .legajoId(entity.getLegajoId())
                .facultadId(entity.getFacultadId())
                .persona(entity.getLegajoId() == null ? null
                        : personaGateway.porLegajo(entity.getLegajoId()).orElse(null))
                .facultad(entity.getFacultadId() == null ? null
                        : facultadGateway.porId(entity.getFacultadId()).orElse(null))
                .build();
    }
}
