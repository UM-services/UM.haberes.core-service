package um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out;

import java.util.Set;

public interface NovedadGateway {
    Set<Long> legajosConNovedades(Integer anho, Integer mes);
}
