package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record AsientoSueldosPropuestaResponse(
        Integer anho,
        Integer mes,
        String concepto,
        List<AsientoSueldosLineaResponse> lineas,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        BigDecimal totalSueldos,
        BigDecimal totalContribuciones,
        List<AdvertenciaAsientoSueldosResponse> advertencias) {
}
