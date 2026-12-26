package um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.DependenciaResumen;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.FacultadResumen;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.PersonaFacultad;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.PersonaResumen;
import um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.web.dto.DependenciaPersonaFacultadResponse;
import um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.web.dto.FacultadPersonaFacultadResponse;
import um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.web.dto.GeograficaPersonaFacultadResponse;
import um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.web.dto.PersonaFacultadRequest;
import um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.web.dto.PersonaFacultadResponse;
import um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.web.dto.PersonaPersonaFacultadResponse;

@Component
public class PersonaFacultadDtoMapper {

    public PersonaFacultad toDomain(PersonaFacultadRequest request) {
        if (request == null) {
            return null;
        }
        return PersonaFacultad.builder()
                .legajoId(request.getLegajoId())
                .facultadId(request.getFacultadId())
                .build();
    }

    public PersonaFacultadResponse toResponse(PersonaFacultad domain) {
        if (domain == null) {
            return null;
        }
        return PersonaFacultadResponse.builder()
                .personaFacultadId(domain.getPersonaFacultadId())
                .legajoId(domain.getLegajoId())
                .facultadId(domain.getFacultadId())
                .persona(toPersona(domain.getPersona()))
                .facultad(toFacultad(domain.getFacultad()))
                .build();
    }

    private PersonaPersonaFacultadResponse toPersona(PersonaResumen p) {
        if (p == null) {
            return null;
        }
        return PersonaPersonaFacultadResponse.builder()
                .legajoId(p.getLegajoId()).documento(p.getDocumento())
                .apellido(p.getApellido()).nombre(p.getNombre())
                .nacimiento(p.getNacimiento()).altaDocente(p.getAltaDocente())
                .ajusteDocente(p.getAjusteDocente()).altaAdministrativa(p.getAltaAdministrativa())
                .ajusteAdministrativo(p.getAjusteAdministrativo()).altaEtec(p.getAltaEtec())
                .estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo())
                .mitadDesarraigo(p.getMitadDesarraigo()).cuil(p.getCuil())
                .posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida())
                .estadoAfip(p.getEstadoAfip()).dependenciaId(p.getDependenciaId())
                .dependencia(toDependencia(p.getDependencia()))
                .salida(p.getSalida()).obraSocial(p.getObraSocial())
                .actividadAfip(p.getActividadAfip()).localidadAfip(p.getLocalidadAfip())
                .situacionAfip(p.getSituacionAfip())
                .modeloContratacionAfip(p.getModeloContratacionAfip()).build();
    }

    private DependenciaPersonaFacultadResponse toDependencia(DependenciaResumen d) {
        if (d == null) {
            return null;
        }
        return DependenciaPersonaFacultadResponse.builder()
                .dependenciaId(d.getDependenciaId()).nombre(d.getNombre())
                .acronimo(d.getAcronimo()).facultadId(d.getFacultadId())
                .geograficaId(d.getGeograficaId())
                .facultad(toFacultad(d.getFacultad()))
                .geografica(toGeografica(d.getGeografica()))
                .build();
    }

    private FacultadPersonaFacultadResponse toFacultad(FacultadResumen f) {
        if (f == null) {
            return null;
        }
        return FacultadPersonaFacultadResponse.builder()
                .facultadId(f.getFacultadId()).nombre(f.getNombre())
                .reducido(f.getReducido()).server(f.getServer())
                .backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                .dbName(f.getDbName()).dsn(f.getDsn()).build();
    }

    private GeograficaPersonaFacultadResponse toGeografica(GeograficaResumen g) {
        if (g == null) {
            return null;
        }
        return GeograficaPersonaFacultadResponse.builder()
                .geograficaId(g.getGeograficaId()).nombre(g.getNombre())
                .reducido(g.getReducido()).desarraigo(g.getDesarraigo())
                .geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build();
    }
}
