package um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out;

import java.util.List;

public interface LiquidacionLoteGateway {
    List<Long> legajosLiquidados(Integer anho, Integer mes);
}
