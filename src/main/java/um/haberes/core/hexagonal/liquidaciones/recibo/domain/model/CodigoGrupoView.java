package um.haberes.core.hexagonal.liquidaciones.recibo.domain.model;

/** Clasificación contable del código de un ítem. */
public record CodigoGrupoView(Integer codigoId, Byte remunerativo, Byte noRemunerativo, Byte deduccion) {
}
