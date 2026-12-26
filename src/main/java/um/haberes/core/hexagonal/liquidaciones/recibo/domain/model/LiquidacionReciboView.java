package um.haberes.core.hexagonal.liquidaciones.recibo.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record LiquidacionReciboView(boolean personaPresente, String apellidoNombre, String cuil,
                                    BigDecimal documento, OffsetDateTime altaAdministrativa,
                                    OffsetDateTime altaDocente) {
}
