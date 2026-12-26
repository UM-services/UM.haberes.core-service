package um.haberes.core.hexagonal.contabilidad.externos.application.exception;

import java.time.OffsetDateTime;

public class EjercicioException extends RuntimeException {
    public EjercicioException(OffsetDateTime lastDate) {
        super("Cannot find Ejercicio for " + lastDate);
    }
}
