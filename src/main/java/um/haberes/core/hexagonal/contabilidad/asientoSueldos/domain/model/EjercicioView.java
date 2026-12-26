package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.time.OffsetDateTime;

public record EjercicioView(OffsetDateTime fechaInicio, OffsetDateTime fechaFinal) {
}
