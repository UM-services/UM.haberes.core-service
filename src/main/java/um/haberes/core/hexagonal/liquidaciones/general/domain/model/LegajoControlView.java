package um.haberes.core.hexagonal.liquidaciones.general.domain.model;

public record LegajoControlView(Long legajoControlId, Long legajoId, Integer anho, Integer mes,
                                Byte liquidado, Byte fusionado, Byte bonoEnviado) {
}
