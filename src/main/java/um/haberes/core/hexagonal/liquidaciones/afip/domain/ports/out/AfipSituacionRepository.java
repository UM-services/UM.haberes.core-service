package um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.AfipSituacion;

public interface AfipSituacionRepository {
    List<AfipSituacion> findAll();
    Optional<AfipSituacion> findByAfipSituacionId(Integer afipSituacionId);
}
