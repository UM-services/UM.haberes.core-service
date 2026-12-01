package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Asiento guardado actualmente para el período (puede no existir). */
public record AsientoActual(
        LocalDate fecha,
        Integer orden,
        List<AsientoSueldosLinea> lineas,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra) {
}
