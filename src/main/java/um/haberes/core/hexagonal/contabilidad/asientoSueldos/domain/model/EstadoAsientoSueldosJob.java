package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

/** Estado del job de generación de imputaciones individuales. */
public enum EstadoAsientoSueldosJob {
    PENDIENTE,
    EN_PROCESO,
    COMPLETADO,
    ERROR,
    CANCELADO
}
