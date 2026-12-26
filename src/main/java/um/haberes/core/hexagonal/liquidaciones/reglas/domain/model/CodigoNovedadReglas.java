package um.haberes.core.hexagonal.liquidaciones.reglas.domain.model;

/** Códigos del catálogo que habilitan un período liquidable por sí solos. */
public enum CodigoNovedadReglas {

    AGUINALDO(3),
    AGUINALDO_ETEC(29),
    VACACIONES(57);

    private final int codigoId;

    CodigoNovedadReglas(int codigoId) {
        this.codigoId = codigoId;
    }

    public boolean coincideCon(Integer codigoId) {
        return codigoId != null && codigoId == this.codigoId;
    }
}
