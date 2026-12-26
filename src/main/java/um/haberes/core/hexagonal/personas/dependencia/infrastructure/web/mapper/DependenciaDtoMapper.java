package um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia;
import um.haberes.core.hexagonal.personas.dependencia.domain.model.FacultadResumen;
import um.haberes.core.hexagonal.personas.dependencia.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.dto.DependenciaResponse;
import um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.dto.FacultadDependenciaResponse;
import um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.dto.GeograficaDependenciaResponse;

@Component
public class DependenciaDtoMapper {

    public DependenciaResponse toResponse(Dependencia domain) {
        if (domain == null) {
            return null;
        }
        return DependenciaResponse.builder()
                .dependenciaId(domain.getDependenciaId())
                .nombre(domain.getNombre())
                .acronimo(domain.getAcronimo())
                .facultadId(domain.getFacultadId())
                .geograficaId(domain.getGeograficaId())
                .facultad(toFacultad(domain.getFacultad()))
                .geografica(toGeografica(domain.getGeografica()))
                .build();
    }

    private FacultadDependenciaResponse toFacultad(FacultadResumen facultad) {
        if (facultad == null) {
            return null;
        }
        return FacultadDependenciaResponse.builder()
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

    private GeograficaDependenciaResponse toGeografica(GeograficaResumen geografica) {
        if (geografica == null) {
            return null;
        }
        return GeograficaDependenciaResponse.builder()
                .geograficaId(geografica.getGeograficaId())
                .nombre(geografica.getNombre())
                .reducido(geografica.getReducido())
                .desarraigo(geografica.getDesarraigo())
                .geograficaIdReemplazo(geografica.getGeograficaIdReemplazo())
                .build();
    }
}
