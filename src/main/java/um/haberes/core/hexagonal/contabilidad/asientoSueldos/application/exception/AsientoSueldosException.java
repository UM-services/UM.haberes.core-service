package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception;

import org.springframework.http.HttpStatus;

/** Errores de negocio de la imputación masiva de haberes. */
public class AsientoSueldosException extends RuntimeException {

    public enum Codigo {
        DATOS_INVALIDOS(HttpStatus.BAD_REQUEST),
        SIN_ACREDITACION(HttpStatus.CONFLICT),
        SIN_TOTALES(HttpStatus.CONFLICT),
        CUENTAS_INEXISTENTES(HttpStatus.BAD_REQUEST),
        ASIENTO_INEXISTENTE(HttpStatus.NOT_FOUND),
        ESCRITURA_FALLIDA(HttpStatus.BAD_GATEWAY),
        COMPENSACION_FALLIDA(HttpStatus.INTERNAL_SERVER_ERROR),
        JOB_EN_CURSO(HttpStatus.CONFLICT),
        JOB_ESTADO(HttpStatus.CONFLICT);

        private final HttpStatus status;

        Codigo(HttpStatus status) {
            this.status = status;
        }

        public HttpStatus status() {
            return status;
        }
    }

    private final Codigo codigo;

    public AsientoSueldosException(Codigo codigo, String message) {
        super(message);
        this.codigo = codigo;
    }

    public AsientoSueldosException(Codigo codigo, String message, Throwable cause) {
        super(message, cause);
        this.codigo = codigo;
    }

    public Codigo getCodigo() {
        return codigo;
    }
}
