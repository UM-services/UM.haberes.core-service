package um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out;

import java.time.OffsetDateTime;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Ejercicio;

public interface EjercicioExternoGateway {
    Ejercicio findByFecha(OffsetDateTime fecha);
}
