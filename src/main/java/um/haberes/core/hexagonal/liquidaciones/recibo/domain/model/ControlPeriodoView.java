package um.haberes.core.hexagonal.liquidaciones.recibo.domain.model;

import java.time.OffsetDateTime;

/** Fechas del control de período impresas en el recibo. */
public record ControlPeriodoView(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta,
        OffsetDateTime fechaPago, OffsetDateTime fechaDeposito) {
}
