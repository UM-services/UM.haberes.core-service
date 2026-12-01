package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AsientoSueldosPeriodoResponse(
        Integer anho,
        Integer mes,
        AcreditacionPeriodoResponse acreditacion,
        TotalesSueldosResponse totales,
        EjercicioPeriodoResponse ejercicio,
        AsientoActualResponse asiento,
        List<DiferenciaPeriodoResponse> diferencias) {

    public record AcreditacionPeriodoResponse(
            Long acreditacionId,
            LocalDate fechaContable,
            Integer ordenContable,
            BigDecimal sueldosOriginal,
            BigDecimal sueldosAjustados,
            BigDecimal contribucionesPatronales) {
    }

    public record TotalesSueldosResponse(
            BigDecimal totalRemunerativo,
            BigDecimal totalNoRemunerativo,
            BigDecimal totalNeto,
            BigDecimal totalImputado,
            BigDecimal totalAportes,
            BigDecimal totalLeyesSociales) {
    }

    public record EjercicioPeriodoResponse(LocalDate desde, LocalDate hasta) {
    }

    public record AsientoActualResponse(
            LocalDate fecha,
            Integer orden,
            List<AsientoSueldosLineaResponse> lineas,
            BigDecimal totalDebe,
            BigDecimal totalHaber,
            boolean cuadra) {
    }

    public record DiferenciaPeriodoResponse(Long legajoId, BigDecimal diferencia, BigDecimal acumulado) {
    }
}
