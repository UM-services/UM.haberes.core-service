package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

/** Etapa del job de generación de imputaciones individuales. */
public enum EtapaAsientoSueldosJob {
    ENCOLADO,
    LIMPIANDO,
    GENERANDO,
    FINALIZANDO
}
