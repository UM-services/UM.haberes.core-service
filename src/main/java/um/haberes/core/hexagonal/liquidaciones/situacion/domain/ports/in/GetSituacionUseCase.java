package um.haberes.core.hexagonal.liquidaciones.situacion.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.situacion.domain.model.Situacion;

public interface GetSituacionUseCase {
    List<Situacion> findAll();
    Situacion findBySituacionId(Integer situacionId);
}
