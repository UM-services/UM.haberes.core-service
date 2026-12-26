package um.haberes.core.hexagonal.liquidaciones.control.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ControlSijpView(OffsetDateTime fechaHasta, BigDecimal maximo1sijp,
                              BigDecimal maximo4sijp, BigDecimal maximo5sijp,
                              BigDecimal minimoAporte) {
}
