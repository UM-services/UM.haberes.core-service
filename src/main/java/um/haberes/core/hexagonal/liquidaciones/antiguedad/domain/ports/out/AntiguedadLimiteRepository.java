package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadLimite;

public interface AntiguedadLimiteRepository {
    Optional<AntiguedadLimite> findByMeses(Integer mesesDocentes);
}
