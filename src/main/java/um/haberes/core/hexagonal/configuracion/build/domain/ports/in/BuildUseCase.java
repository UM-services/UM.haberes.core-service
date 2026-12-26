package um.haberes.core.hexagonal.configuracion.build.domain.ports.in;

import um.haberes.core.hexagonal.configuracion.build.domain.model.Build;

public interface BuildUseCase {
    Build findLast();
    Build add(Build build);
}
