package um.haberes.core.hexagonal.configuracion.build.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.configuracion.build.domain.model.Build;

public interface BuildRepository {
    Optional<Build> findLast();
    Build save(Build build);
}
