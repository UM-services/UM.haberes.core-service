package um.haberes.core.hexagonal.liquidaciones.general.domain.model;

import java.math.BigDecimal;

public record PersonaView(Long legajoId, BigDecimal documento, String apellido, String nombre,
                          Integer estado, String liquida, Integer dependenciaId, String salida) {
}
