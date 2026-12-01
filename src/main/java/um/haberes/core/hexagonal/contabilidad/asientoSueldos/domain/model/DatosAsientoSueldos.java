package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;
import java.util.List;

/** Datos para registrar el asiento de sueldos de un período. */
public record DatosAsientoSueldos(
        Integer anho,
        Integer mes,
        Integer numero,
        String concepto,
        BigDecimal sueldosOriginal,
        BigDecimal sueldosAjustado,
        BigDecimal contribucionesPatronales,
        List<AsientoSueldosLinea> lineas) {
}
