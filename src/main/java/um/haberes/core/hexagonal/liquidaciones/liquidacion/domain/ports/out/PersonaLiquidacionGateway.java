package um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.out;

import java.util.Map;
import java.util.Set;

import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.PersonaLiquidacion;

public interface PersonaLiquidacionGateway {

    Map<Long, PersonaLiquidacion> porLegajos(Set<Long> legajoIds);
}
