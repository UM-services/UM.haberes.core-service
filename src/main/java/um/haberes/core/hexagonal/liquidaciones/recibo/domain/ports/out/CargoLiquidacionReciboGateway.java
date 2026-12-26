package um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out;

import java.util.Optional;

public interface CargoLiquidacionReciboGateway {

    Optional<String> primeraCategoriaNombre(Long legajoId, Integer anho, Integer mes);
}
