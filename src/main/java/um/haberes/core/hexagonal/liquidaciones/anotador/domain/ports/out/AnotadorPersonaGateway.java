package um.haberes.core.hexagonal.liquidaciones.anotador.domain.ports.out;

import java.util.List;

public interface AnotadorPersonaGateway {
    List<Long> findLegajoIdsByFiltro(String filtro);
}
