package um.haberes.core.model.extern;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/** Asiento de sueldos devuelto por tesoreria-core. */
public record AsientoSueldosExternoResponse(
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime fecha,
        Integer orden,
        String vinculo,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        List<AsientoSueldosExternoLineaResponse> lineas) {
}
