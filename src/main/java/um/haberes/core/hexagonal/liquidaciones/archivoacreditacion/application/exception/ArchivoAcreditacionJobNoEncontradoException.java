package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception;

/** El job solicitado no existe. */
public class ArchivoAcreditacionJobNoEncontradoException extends RuntimeException {

    public ArchivoAcreditacionJobNoEncontradoException(String jobId) {
        super("No existe el job de archivo de acreditación " + jobId);
    }
}
