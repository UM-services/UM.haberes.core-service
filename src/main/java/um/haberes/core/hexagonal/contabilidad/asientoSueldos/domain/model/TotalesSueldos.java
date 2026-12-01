package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;

/** Totales del período que muestra la pantalla de imputación masiva. */
public record TotalesSueldos(
        BigDecimal totalRemunerativo,
        BigDecimal totalNoRemunerativo,
        BigDecimal totalNeto,
        BigDecimal totalImputado,
        BigDecimal totalAportes,
        BigDecimal totalLeyesSociales) {
}
