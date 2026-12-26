package um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out;

import java.util.List;

public interface NovedadesReglasGateway {

    List<Integer> codigosPorLegajo(Long legajoId, Integer anho, Integer mes);
}
