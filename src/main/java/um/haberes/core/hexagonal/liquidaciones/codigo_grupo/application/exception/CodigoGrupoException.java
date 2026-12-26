package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.application.exception;

public class CodigoGrupoException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public CodigoGrupoException(Integer codigoId) {
        super("Cannot find CodigoGrupoEntity " + codigoId);
    }
}
