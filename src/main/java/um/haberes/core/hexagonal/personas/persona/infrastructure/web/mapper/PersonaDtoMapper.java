package um.haberes.core.hexagonal.personas.persona.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.model.DependenciaPersona;
import um.haberes.core.hexagonal.personas.persona.domain.model.FacultadPersonaResumen;
import um.haberes.core.hexagonal.personas.persona.domain.model.GeograficaPersonaResumen;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.hexagonal.personas.persona.domain.model.PersonaSearch;
import um.haberes.core.hexagonal.personas.persona.domain.model.PersonaPatch;
import um.haberes.core.hexagonal.personas.persona.domain.model.UploadedFile;
import um.haberes.core.hexagonal.personas.persona.infrastructure.web.dto.DependenciaPersonaResponse;
import um.haberes.core.hexagonal.personas.persona.infrastructure.web.dto.FacultadPersonaResponse;
import um.haberes.core.hexagonal.personas.persona.infrastructure.web.dto.GeograficaPersonaResponse;
import um.haberes.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaPatchRequest;
import um.haberes.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaRequest;
import um.haberes.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaResponse;
import um.haberes.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaSearchResponse;
import um.haberes.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaUploadRequest;

@Component
@RequiredArgsConstructor
public class PersonaDtoMapper {

    public Persona toDomain(PersonaRequest request) {
        if (request == null) {
            return null;
        }
        Persona.PersonaBuilder builder = Persona.builder()
                .legajoId(request.getLegajoId())
                .nacimiento(request.getNacimiento())
                .altaDocente(request.getAltaDocente())
                .altaAdministrativa(request.getAltaAdministrativa())
                .altaEtec(request.getAltaEtec())
                .situacionId(request.getSituacionId())
                .dependenciaId(request.getDependenciaId())
                .salida(request.getSalida())
                .obraSocial(request.getObraSocial())
                .actividadAfip(request.getActividadAfip())
                .localidadAfip(request.getLocalidadAfip())
                .modeloContratacionAfip(request.getModeloContratacionAfip());
        if (request.getDocumento() != null) {
            builder.documento(request.getDocumento());
        }
        if (request.getApellido() != null) {
            builder.apellido(request.getApellido());
        }
        if (request.getNombre() != null) {
            builder.nombre(request.getNombre());
        }
        if (request.getAjusteDocente() != null) {
            builder.ajusteDocente(request.getAjusteDocente());
        }
        if (request.getAjusteAdministrativo() != null) {
            builder.ajusteAdministrativo(request.getAjusteAdministrativo());
        }
        if (request.getEstadoCivil() != null) {
            builder.estadoCivil(request.getEstadoCivil());
        }
        if (request.getReemplazoDesarraigo() != null) {
            builder.reemplazoDesarraigo(request.getReemplazoDesarraigo());
        }
        if (request.getMitadDesarraigo() != null) {
            builder.mitadDesarraigo(request.getMitadDesarraigo());
        }
        if (request.getCuil() != null) {
            builder.cuil(request.getCuil());
        }
        if (request.getPosgrado() != null) {
            builder.posgrado(request.getPosgrado());
        }
        if (request.getEstado() != null) {
            builder.estado(request.getEstado());
        }
        if (request.getLiquida() != null) {
            builder.liquida(request.getLiquida());
        }
        if (request.getEstadoAfip() != null) {
            builder.estadoAfip(request.getEstadoAfip());
        }
        if (request.getSituacionAfip() != null) {
            builder.situacionAfip(request.getSituacionAfip());
        }
        return builder.build();
    }

    public PersonaPatch toDomain(PersonaPatchRequest request) {
        if (request == null) {
            return null;
        }
        return PersonaPatch.builder()
                .documento(request.getDocumento())
                .apellido(request.getApellido())
                .nombre(request.getNombre())
                .nacimiento(request.getNacimiento())
                .altaDocente(request.getAltaDocente())
                .ajusteDocente(request.getAjusteDocente())
                .altaAdministrativa(request.getAltaAdministrativa())
                .ajusteAdministrativo(request.getAjusteAdministrativo())
                .altaEtec(request.getAltaEtec())
                .estadoCivil(request.getEstadoCivil())
                .situacionId(request.getSituacionId())
                .reemplazoDesarraigo(request.getReemplazoDesarraigo())
                .mitadDesarraigo(request.getMitadDesarraigo())
                .cuil(request.getCuil())
                .posgrado(request.getPosgrado())
                .estado(request.getEstado())
                .liquida(request.getLiquida())
                .estadoAfip(request.getEstadoAfip())
                .dependenciaId(request.getDependenciaId())
                .salida(request.getSalida())
                .obraSocial(request.getObraSocial())
                .actividadAfip(request.getActividadAfip())
                .localidadAfip(request.getLocalidadAfip())
                .situacionAfip(request.getSituacionAfip())
                .modeloContratacionAfip(request.getModeloContratacionAfip())
                .build();
    }

    public PersonaResponse toResponse(Persona domain) {
        if (domain == null) {
            return null;
        }
        return PersonaResponse.builder()
                .legajoId(domain.getLegajoId())
                .documento(domain.getDocumento())
                .apellido(domain.getApellido())
                .nombre(domain.getNombre())
                .nacimiento(domain.getNacimiento())
                .altaDocente(domain.getAltaDocente())
                .ajusteDocente(domain.getAjusteDocente())
                .altaAdministrativa(domain.getAltaAdministrativa())
                .ajusteAdministrativo(domain.getAjusteAdministrativo())
                .altaEtec(domain.getAltaEtec())
                .estadoCivil(domain.getEstadoCivil())
                .situacionId(domain.getSituacionId())
                .reemplazoDesarraigo(domain.getReemplazoDesarraigo())
                .mitadDesarraigo(domain.getMitadDesarraigo())
                .cuil(domain.getCuil())
                .posgrado(domain.getPosgrado())
                .estado(domain.getEstado())
                .liquida(domain.getLiquida())
                .estadoAfip(domain.getEstadoAfip())
                .dependenciaId(domain.getDependenciaId())
                .dependencia(toDependenciaResponse(domain.getDependencia()))
                .salida(domain.getSalida())
                .obraSocial(domain.getObraSocial())
                .actividadAfip(domain.getActividadAfip())
                .localidadAfip(domain.getLocalidadAfip())
                .situacionAfip(domain.getSituacionAfip())
                .modeloContratacionAfip(domain.getModeloContratacionAfip())
                .build();
    }

    private DependenciaPersonaResponse toDependenciaResponse(DependenciaPersona dependencia) {
        if (dependencia == null) {
            return null;
        }
        return DependenciaPersonaResponse.builder()
                .dependenciaId(dependencia.getDependenciaId())
                .nombre(dependencia.getNombre())
                .acronimo(dependencia.getAcronimo())
                .facultadId(dependencia.getFacultadId())
                .geograficaId(dependencia.getGeograficaId())
                .facultad(toFacultadResponse(dependencia.getFacultad()))
                .geografica(toGeograficaResponse(dependencia.getGeografica()))
                .build();
    }

    private FacultadPersonaResponse toFacultadResponse(FacultadPersonaResumen facultad) {
        if (facultad == null) {
            return null;
        }
        return FacultadPersonaResponse.builder()
                .facultadId(facultad.getFacultadId())
                .nombre(facultad.getNombre())
                .reducido(facultad.getReducido())
                .server(facultad.getServer())
                .backendServer(facultad.getBackendServer())
                .backendPort(facultad.getBackendPort())
                .dbName(facultad.getDbName())
                .dsn(facultad.getDsn())
                .build();
    }

    private GeograficaPersonaResponse toGeograficaResponse(GeograficaPersonaResumen geografica) {
        if (geografica == null) {
            return null;
        }
        return GeograficaPersonaResponse.builder()
                .geograficaId(geografica.getGeograficaId())
                .nombre(geografica.getNombre())
                .reducido(geografica.getReducido())
                .desarraigo(geografica.getDesarraigo())
                .geograficaIdReemplazo(geografica.getGeograficaIdReemplazo())
                .build();
    }

    public PersonaSearchResponse toSearchResponse(PersonaSearch domain) {
        if (domain == null) {
            return null;
        }
        return PersonaSearchResponse.builder()
                .legajoId(domain.getLegajoId())
                .documento(domain.getDocumento())
                .apellido(domain.getApellido())
                .nombre(domain.getNombre())
                .nacimiento(domain.getNacimiento())
                .altaDocente(domain.getAltaDocente())
                .ajusteDocente(domain.getAjusteDocente())
                .altaAdministrativa(domain.getAltaAdministrativa())
                .ajusteAdministrativo(domain.getAjusteAdministrativo())
                .altaEtec(domain.getAltaEtec())
                .estadoCivil(domain.getEstadoCivil())
                .situacionId(domain.getSituacionId())
                .reemplazoDesarraigo(domain.getReemplazoDesarraigo())
                .mitadDesarraigo(domain.getMitadDesarraigo())
                .cuil(domain.getCuil())
                .posgrado(domain.getPosgrado())
                .estado(domain.getEstado())
                .liquida(domain.getLiquida())
                .estadoAfip(domain.getEstadoAfip())
                .dependenciaId(domain.getDependenciaId())
                .salida(domain.getSalida())
                .obraSocial(domain.getObraSocial())
                .actividadAfip(domain.getActividadAfip())
                .localidadAfip(domain.getLocalidadAfip())
                .situacionAfip(domain.getSituacionAfip())
                .modeloContratacionAfip(domain.getModeloContratacionAfip())
                .search(domain.getSearch())
                .build();
    }

    public UploadedFile toUploadedFile(PersonaUploadRequest request) {
        if (request == null) {
            return null;
        }
        return UploadedFile.builder()
                .filename(request.getFilename())
                .base64(request.getBase64())
                .build();
    }
}
