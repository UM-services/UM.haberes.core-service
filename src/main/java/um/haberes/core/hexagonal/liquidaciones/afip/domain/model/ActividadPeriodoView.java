package um.haberes.core.hexagonal.liquidaciones.afip.domain.model;

/** Actividad registral del legajo en un período (read model local de AFIP). */
public record ActividadPeriodoView(Long legajoId, Byte docente) {
}
