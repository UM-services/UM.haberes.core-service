package um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out;

import java.math.BigDecimal;
import java.util.Optional;

public interface ControlItemDetalleGateway {

    Optional<ControlPorcentajes> porcentajesPorPeriodo(Integer anho, Integer mes);

    record ControlPorcentajes(BigDecimal jubilaem, BigDecimal inssjpem, BigDecimal osociaem) {
    }
}
