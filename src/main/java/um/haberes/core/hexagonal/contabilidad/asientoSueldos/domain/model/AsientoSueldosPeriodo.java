package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.util.List;

/** Estado completo de un período en la pantalla de imputación masiva. */
public record AsientoSueldosPeriodo(
        Integer anho,
        Integer mes,
        AcreditacionPeriodo acreditacion,
        TotalesSueldos totales,
        EjercicioPeriodo ejercicio,
        AsientoActual asiento,
        List<DiferenciaPeriodo> diferencias) {
}
