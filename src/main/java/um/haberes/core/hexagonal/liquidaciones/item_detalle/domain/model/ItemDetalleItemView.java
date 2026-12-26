package um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model;

import java.math.BigDecimal;

public record ItemDetalleItemView(Integer codigoId, String codigoNombre, BigDecimal importe) {
}
