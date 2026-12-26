package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ItemAsientoGateway {

    Optional<BigDecimal> importePorLegajoYCodigos(Long legajoId, Integer anho, Integer mes, List<Integer> codigos);
}
