package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AsientoSueldosResultadoResponse(
        Integer anho,
        Integer mes,
        LocalDate fecha,
        Integer orden,
        String vinculo,
        List<AsientoSueldosLineaResponse> lineas,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        List<AdvertenciaAsientoSueldosResponse> advertencias) {
}
