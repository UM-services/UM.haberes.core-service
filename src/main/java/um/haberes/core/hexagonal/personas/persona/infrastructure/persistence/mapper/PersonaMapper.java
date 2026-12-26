package um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.hexagonal.personas.persona.domain.model.PersonaSnapshot;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.DependenciaPersonaGateway;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity.PersonaEntityBuilder;

@Component
@RequiredArgsConstructor
public class PersonaMapper {

    private final DependenciaPersonaGateway dependenciaGateway;

    public PersonaEntity toEntity(Persona domain) {
        if (domain == null) {
            return null;
        }
        PersonaEntityBuilder builder = PersonaEntity.builder()
                .legajoId(domain.getLegajoId())
                .nacimiento(domain.getNacimiento())
                .altaDocente(domain.getAltaDocente())
                .ajusteDocente(domain.getAjusteDocente())
                .altaAdministrativa(domain.getAltaAdministrativa())
                .altaEtec(domain.getAltaEtec())
                .ajusteAdministrativo(domain.getAjusteAdministrativo())
                .situacionId(domain.getSituacionId())
                .posgrado(domain.getPosgrado())
                .estado(domain.getEstado())
                .estadoAfip(domain.getEstadoAfip())
                .dependenciaId(domain.getDependenciaId())
                .salida(domain.getSalida())
                .obraSocial(domain.getObraSocial())
                .actividadAfip(domain.getActividadAfip())
                .localidadAfip(domain.getLocalidadAfip())
                .situacionAfip(domain.getSituacionAfip())
                .modeloContratacionAfip(domain.getModeloContratacionAfip());
        if (domain.getDocumento() != null) {
            builder.documento(domain.getDocumento());
        }
        if (domain.getApellido() != null) {
            builder.apellido(domain.getApellido());
        }
        if (domain.getNombre() != null) {
            builder.nombre(domain.getNombre());
        }
        if (domain.getEstadoCivil() != null) {
            builder.estadoCivil(domain.getEstadoCivil());
        }
        if (domain.getReemplazoDesarraigo() != null) {
            builder.reemplazoDesarraigo(domain.getReemplazoDesarraigo());
        }
        if (domain.getMitadDesarraigo() != null) {
            builder.mitadDesarraigo(domain.getMitadDesarraigo());
        }
        if (domain.getCuil() != null) {
            builder.cuil(domain.getCuil());
        }
        if (domain.getLiquida() != null) {
            builder.liquida(domain.getLiquida());
        }
        return builder.build();
    }

    public Persona toDomain(PersonaEntity entity) {
        if (entity == null) {
            return null;
        }
        Persona.PersonaBuilder builder = Persona.builder()
                .legajoId(entity.getLegajoId())
                .nacimiento(entity.getNacimiento())
                .altaDocente(entity.getAltaDocente())
                .ajusteDocente(entity.getAjusteDocente())
                .altaAdministrativa(entity.getAltaAdministrativa())
                .altaEtec(entity.getAltaEtec())
                .ajusteAdministrativo(entity.getAjusteAdministrativo())
                .situacionId(entity.getSituacionId())
                .posgrado(entity.getPosgrado())
                .estado(entity.getEstado())
                .estadoAfip(entity.getEstadoAfip())
                .dependenciaId(entity.getDependenciaId())
                .dependencia(dependenciaGateway.porId(entity.getDependenciaId()).orElse(null))
                .salida(entity.getSalida())
                .obraSocial(entity.getObraSocial())
                .actividadAfip(entity.getActividadAfip())
                .localidadAfip(entity.getLocalidadAfip())
                .situacionAfip(entity.getSituacionAfip())
                .modeloContratacionAfip(entity.getModeloContratacionAfip());
        if (entity.getDocumento() != null) {
            builder.documento(entity.getDocumento());
        }
        if (entity.getApellido() != null) {
            builder.apellido(entity.getApellido());
        }
        if (entity.getNombre() != null) {
            builder.nombre(entity.getNombre());
        }
        if (entity.getEstadoCivil() != null) {
            builder.estadoCivil(entity.getEstadoCivil());
        }
        if (entity.getReemplazoDesarraigo() != null) {
            builder.reemplazoDesarraigo(entity.getReemplazoDesarraigo());
        }
        if (entity.getMitadDesarraigo() != null) {
            builder.mitadDesarraigo(entity.getMitadDesarraigo());
        }
        if (entity.getCuil() != null) {
            builder.cuil(entity.getCuil());
        }
        if (entity.getLiquida() != null) {
            builder.liquida(entity.getLiquida());
        }
        return builder.build();
    }

    public PersonaSnapshot toSnapshot(PersonaEntity entity) {
        if (entity == null) {
            return null;
        }
        return PersonaSnapshot.builder()
                .legajoId(entity.getLegajoId())
                .documento(entity.getDocumento())
                .apellido(entity.getApellido())
                .nombre(entity.getNombre())
                .nacimiento(entity.getNacimiento())
                .altaDocente(entity.getAltaDocente())
                .ajusteDocente(entity.getAjusteDocente())
                .altaAdministrativa(entity.getAltaAdministrativa())
                .ajusteAdministrativo(entity.getAjusteAdministrativo())
                .altaEtec(entity.getAltaEtec())
                .estadoCivil(entity.getEstadoCivil())
                .situacionId(entity.getSituacionId())
                .reemplazoDesarraigo(entity.getReemplazoDesarraigo())
                .mitadDesarraigo(entity.getMitadDesarraigo())
                .cuil(entity.getCuil())
                .posgrado(entity.getPosgrado())
                .estado(entity.getEstado())
                .liquida(entity.getLiquida())
                .estadoAfip(entity.getEstadoAfip())
                .dependenciaId(entity.getDependenciaId())
                .salida(entity.getSalida())
                .obraSocial(entity.getObraSocial())
                .actividadAfip(entity.getActividadAfip())
                .localidadAfip(entity.getLocalidadAfip())
                .situacionAfip(entity.getSituacionAfip())
                .modeloContratacionAfip(entity.getModeloContratacionAfip())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }
}
