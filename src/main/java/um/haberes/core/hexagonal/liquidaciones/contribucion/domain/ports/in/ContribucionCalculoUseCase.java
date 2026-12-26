package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.in;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ConciliacionContribuciones;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContribucionLegajo;

public interface ContribucionCalculoUseCase {

    List<ContribucionLegajo> calcular(Integer anho, Integer mes, List<Long> legajoIds);

    ConciliacionContribuciones conciliar(Integer anho, Integer mes, List<Long> legajoIds);
}
