package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.time.LocalDate;

/** Rango del ejercicio contable que cubre el período. */
public record EjercicioPeriodo(LocalDate desde, LocalDate hasta) {
}
