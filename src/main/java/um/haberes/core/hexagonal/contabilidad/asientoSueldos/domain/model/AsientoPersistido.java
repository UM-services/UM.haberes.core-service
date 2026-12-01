package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Asiento de sueldos tal como lo devuelve el escritor contable (tesoreria-core). */
public record AsientoPersistido(
        LocalDate fecha,
        Integer orden,
        String vinculo,
        List<AsientoSueldosLinea> lineas,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra) {
}
