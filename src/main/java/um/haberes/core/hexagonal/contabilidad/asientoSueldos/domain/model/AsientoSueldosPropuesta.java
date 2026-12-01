package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;
import java.util.List;

/** Propuesta del asiento de sueldos de un período, antes de persistirse. */
public record AsientoSueldosPropuesta(
        Integer anho,
        Integer mes,
        String concepto,
        List<AsientoSueldosLinea> lineas,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        BigDecimal totalSueldos,
        BigDecimal totalContribuciones,
        List<AdvertenciaAsientoSueldos> advertencias) {
}
