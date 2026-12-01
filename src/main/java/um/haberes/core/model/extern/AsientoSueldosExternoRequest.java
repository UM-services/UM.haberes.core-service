package um.haberes.core.model.extern;

import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/** Alta (o reemplazo) del asiento de sueldos en tesoreria-core. */
public record AsientoSueldosExternoRequest(
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime fecha,
        Integer numero,
        String vinculo,
        String concepto,
        List<AsientoSueldosExternoLinea> lineas) {
}
