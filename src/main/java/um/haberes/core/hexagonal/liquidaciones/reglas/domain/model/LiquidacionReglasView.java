package um.haberes.core.hexagonal.liquidaciones.reglas.domain.model;

/** Datos mínimos de la liquidación del período anterior para evaluar elegibilidad. */
public record LiquidacionReglasView(Integer estado, String liquida) {
}
