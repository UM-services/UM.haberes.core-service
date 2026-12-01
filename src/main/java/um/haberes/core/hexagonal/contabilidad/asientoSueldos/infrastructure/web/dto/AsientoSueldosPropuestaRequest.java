package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record AsientoSueldosPropuestaRequest(
        Integer anho,
        Integer mes,
        BigDecimal sueldosAjustado,
        List<AsientoSueldosLineaRequest> lineasManuales) {
}
