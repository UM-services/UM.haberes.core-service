package um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.AfipSituacion;

public interface GetAfipSituacionUseCase {
    List<AfipSituacion> findAll();
    AfipSituacion findByAfipSituacionId(Integer afipSituacionId);
}
