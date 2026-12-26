package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.Antiguedad;

public interface GetAntiguedadByPeriodoUseCase {
    List<Antiguedad> findAllByPeriodo(Integer anho, Integer mes, Integer limit);
}
