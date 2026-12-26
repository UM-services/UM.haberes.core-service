package um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in;

import java.time.OffsetDateTime;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Ejercicio;

public interface GetEjercicioExternoUseCase {
    Ejercicio findByPeriodo(Integer anho, Integer mes);
    Ejercicio findByFecha(OffsetDateTime fecha);
}
