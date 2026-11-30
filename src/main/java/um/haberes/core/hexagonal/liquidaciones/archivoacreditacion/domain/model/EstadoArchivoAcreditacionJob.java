package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

/** Estado del job de generación del archivo de acreditación. */
public enum EstadoArchivoAcreditacionJob {

    PENDIENTE,
    EN_PROCESO,
    COMPLETADO,
    ERROR,
    CANCELADO
}
