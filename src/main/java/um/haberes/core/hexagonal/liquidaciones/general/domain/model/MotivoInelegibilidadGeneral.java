package um.haberes.core.hexagonal.liquidaciones.general.domain.model;

/** Motivos de inelegibilidad en el vocabulario del proceso general. */
public enum MotivoInelegibilidadGeneral {
    BLOQUEADA,
    PERSONA_INEXISTENTE,
    SIN_LIQUIDACION_ANTERIOR,
    PERSONA_NO_LIQUIDABLE
}
