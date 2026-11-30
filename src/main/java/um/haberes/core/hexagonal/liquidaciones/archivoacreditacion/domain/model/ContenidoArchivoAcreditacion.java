package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

/** Archivo binario asociado a un job. */
public record ContenidoArchivoAcreditacion(String nombreArchivo, byte[] contenido, String hashSha256) {
}
