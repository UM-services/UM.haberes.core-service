package um.haberes.core.hexagonal.personas.persona.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.model.DependenciaPersona;
import um.haberes.core.hexagonal.personas.persona.domain.model.FacultadPersonaResumen;
import um.haberes.core.hexagonal.personas.persona.domain.model.GeograficaPersonaResumen;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.DependenciaPersonaGateway;

@Component
@RequiredArgsConstructor
public class DependenciaPersonaGatewayAdapter implements DependenciaPersonaGateway {

    private final GetDependenciaByIdUseCase getDependenciaByIdUseCase;

    @Override
    public Optional<DependenciaPersona> porId(Integer dependenciaId) {
        if (dependenciaId == null) {
            return Optional.empty();
        }
        return getDependenciaByIdUseCase.getDependenciaById(dependenciaId).map(d -> {
            var f = d.getFacultad();
            var g = d.getGeografica();
            return DependenciaPersona.builder()
                    .dependenciaId(d.getDependenciaId())
                    .nombre(d.getNombre())
                    .acronimo(d.getAcronimo())
                    .facultadId(d.getFacultadId())
                    .geograficaId(d.getGeograficaId())
                    .facultad(f == null ? null : FacultadPersonaResumen.builder()
                            .facultadId(f.getFacultadId())
                            .nombre(f.getNombre())
                            .reducido(f.getReducido())
                            .server(f.getServer())
                            .backendServer(f.getBackendServer())
                            .backendPort(f.getBackendPort())
                            .dbName(f.getDbName())
                            .dsn(f.getDsn())
                            .build())
                    .geografica(g == null ? null : GeograficaPersonaResumen.builder()
                            .geograficaId(g.getGeograficaId())
                            .nombre(g.getNombre())
                            .reducido(g.getReducido())
                            .desarraigo(g.getDesarraigo())
                            .geograficaIdReemplazo(g.getGeograficaIdReemplazo())
                            .build())
                    .build();
        });
    }
}
