package um.haberes.core.hexagonal.liquidaciones.individual.domain.model;

/** Motivos de inelegibilidad en el vocabulario de la liquidación individual. */
public enum MotivoInelegibilidadIndividual {
    BLOQUEADA,
    PERSONA_INEXISTENTE,
    SIN_LIQUIDACION_ANTERIOR,
    PERSONA_NO_LIQUIDABLE
}
