package um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model;

public record LegajoControlView(Long legajoControlId, Long legajoId, Integer anho, Integer mes,
                                Byte liquidado, Byte fusionado, Byte bonoEnviado) {
}
