package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record GenerarAsientoSueldosRequest(
        Integer anho,
        Integer mes,
        Integer numero,
        String concepto,
        BigDecimal sueldosOriginal,
        BigDecimal sueldosAjustado,
        BigDecimal contribucionesPatronales,
        List<AsientoSueldosLineaRequest> lineas) {
}
