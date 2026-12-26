package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model;

/** Liquidación con datos de persona que necesita el cálculo de contribuciones. */
public record LiquidacionContribucionDatos(Long legajoId, Integer anho, Integer mes, boolean personaPresente,
                                           Long personaId, String cuil, String apellido, String nombre,
                                           String apellidoNombre, Integer estado, Integer estadoAfip,
                                           Integer situacionAfip, Integer actividadAfip, Integer localidadAfip,
                                           Integer modeloContratacionAfip, Long obraSocial) {
}
