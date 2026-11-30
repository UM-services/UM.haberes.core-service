package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception;

/** El archivo ya no está disponible porque se purgó por retención. */
public class ContenidoArchivoAcreditacionNoDisponibleException extends RuntimeException {

    public ContenidoArchivoAcreditacionNoDisponibleException(String jobId) {
        super("El contenido del job " + jobId + " ya no está disponible");
    }
}
