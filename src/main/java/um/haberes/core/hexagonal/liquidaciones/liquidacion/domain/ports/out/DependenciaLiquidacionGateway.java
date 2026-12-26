package um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.out;

import java.util.Map;
import java.util.Set;

import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.DependenciaLiquidacion;

public interface DependenciaLiquidacionGateway {

    Map<Integer, DependenciaLiquidacion> porIds(Set<Integer> dependenciaIds);
}
