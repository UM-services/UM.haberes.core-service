package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ItemAcreditacionView;

public interface ItemAcreditacionGateway {

    List<ItemAcreditacionView> netoPositivo(Integer anho, Integer mes);

    Optional<BigDecimal> importePorUnique(Long legajoId, Integer anho, Integer mes, Integer codigoId);
}
