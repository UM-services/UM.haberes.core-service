package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception;

/** Transición de estado inválida del job. */
public class ArchivoAcreditacionJobEstadoException extends RuntimeException {

    public ArchivoAcreditacionJobEstadoException(String mensaje) {
        super(mensaje);
    }
}
