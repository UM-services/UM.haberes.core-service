package um.haberes.core.hexagonal.configuracion.build.infrastructure.persistence.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.build.domain.model.Build;
import um.haberes.core.hexagonal.configuracion.build.domain.ports.out.BuildRepository;
import um.haberes.core.hexagonal.configuracion.build.infrastructure.persistence.entity.BuildEntity;
import um.haberes.core.hexagonal.configuracion.build.infrastructure.persistence.repository.JpaBuildRepository;

@Component
@RequiredArgsConstructor
public class JpaBuildRepositoryAdapter implements BuildRepository {
    private final JpaBuildRepository repository;
    @Override public Optional<Build> findLast() { return repository.findTopByOrderByBuildDesc().map(this::toDomain); }
    @Override public Build save(Build build) { return toDomain(repository.save(new BuildEntity(build.getBuild()))); }
    private Build toDomain(BuildEntity e) {
        if (e == null) return null;
        return Build.builder().build(e.getBuild()).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
