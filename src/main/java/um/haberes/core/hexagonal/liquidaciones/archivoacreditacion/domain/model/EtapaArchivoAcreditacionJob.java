package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

/** Etapa de avance del job de generación del archivo. */
public enum EtapaArchivoAcreditacionJob {

    ENCOLADO,
    PREPARANDO,
    GENERANDO,
    GUARDANDO
}
