package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Asiento de sueldos ya persistido en tesoreria-core. */
public record AsientoSueldosResultado(
        Integer anho,
        Integer mes,
        LocalDate fecha,
        Integer orden,
        String vinculo,
        List<AsientoSueldosLinea> lineas,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        List<AdvertenciaAsientoSueldos> advertencias) {
}
