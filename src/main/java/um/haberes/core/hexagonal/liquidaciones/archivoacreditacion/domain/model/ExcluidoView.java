package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

public record ExcluidoView(Long legajoId) {
    public Long getLegajoId() {
        return legajoId;
    }
}
