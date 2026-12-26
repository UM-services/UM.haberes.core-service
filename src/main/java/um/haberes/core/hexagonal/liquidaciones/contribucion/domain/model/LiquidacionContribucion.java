package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model;

/** Datos de la liquidación necesarios para calcular el contexto AFIP de contribuciones. */
public record LiquidacionContribucion(Long legajoId, Integer anho, Integer mes, Long personaId,
                                     String cuil, String apellido, String nombre, Integer estado,
                                     Integer estadoAfip, Integer situacionAfip, Integer actividadAfip,
                                     Integer localidadAfip, Integer modeloContratacionAfip, Long obraSocial) {
}
