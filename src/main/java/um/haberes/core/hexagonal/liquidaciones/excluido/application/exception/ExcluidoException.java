package um.haberes.core.hexagonal.liquidaciones.excluido.application.exception;

public class ExcluidoException extends RuntimeException {
    private static final long serialVersionUID = 8235852665295644400L;
    public ExcluidoException(Long legajoId, Integer anho, Integer mes) {
        super("Cannot find ExcluidoEntity " + legajoId + "/" + anho + "/" + mes);
    }
    public ExcluidoException(Long excluidoId) {
        super("Cannot find ExcluidoEntity " + excluidoId);
    }
}
