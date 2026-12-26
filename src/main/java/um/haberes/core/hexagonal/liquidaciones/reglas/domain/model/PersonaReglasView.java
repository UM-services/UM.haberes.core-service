package um.haberes.core.hexagonal.liquidaciones.reglas.domain.model;

/** Datos mínimos de una persona para evaluar elegibilidad. */
public record PersonaReglasView(Integer estado, String liquida) {
}
