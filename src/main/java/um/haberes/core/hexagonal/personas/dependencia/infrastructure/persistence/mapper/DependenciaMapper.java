package um.haberes.core.hexagonal.personas.dependencia.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.out.FacultadDependenciaGateway;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.out.GeograficaDependenciaGateway;
import um.haberes.core.hexagonal.personas.dependencia.infrastructure.persistence.entity.DependenciaEntity;

@Component
@RequiredArgsConstructor
public class DependenciaMapper {

    private final FacultadDependenciaGateway facultadGateway;

    private final GeograficaDependenciaGateway geograficaGateway;

    public DependenciaEntity toEntity(Dependencia domain) {
        if (domain == null) {
            return null;
        }
        DependenciaEntity.DependenciaEntityBuilder builder = DependenciaEntity.builder()
                .dependenciaId(domain.getDependenciaId())
                .facultadId(domain.getFacultadId())
                .geograficaId(domain.getGeograficaId());
        if (domain.getNombre() != null) {
            builder.nombre(domain.getNombre());
        }
        if (domain.getAcronimo() != null) {
            builder.acronimo(domain.getAcronimo());
        }
        return builder.build();
    }

    public Dependencia toDomain(DependenciaEntity entity) {
        if (entity == null) {
            return null;
        }
        Dependencia.DependenciaBuilder builder = Dependencia.builder()
                .dependenciaId(entity.getDependenciaId())
                .facultadId(entity.getFacultadId())
                .geograficaId(entity.getGeograficaId())
                .facultad(facultadGateway.porId(entity.getFacultadId()).orElse(null))
                .geografica(geograficaGateway.porId(entity.getGeograficaId()).orElse(null))
                .created(entity.getCreated())
                .updated(entity.getUpdated());
        if (entity.getNombre() != null) {
            builder.nombre(entity.getNombre());
        }
        if (entity.getAcronimo() != null) {
            builder.acronimo(entity.getAcronimo());
        }
        return builder.build();
    }
}
