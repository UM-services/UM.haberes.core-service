package um.haberes.core.hexagonal.liquidaciones.legajo_banco.application.exception;

import java.text.MessageFormat;

public class LegajoBancoException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public LegajoBancoException(Long legajoId, Integer anho, Integer mes, String cbu) {
        super(MessageFormat.format("Cannot find LegajoBancoEntity {0}/{1}/{2}/{3}", legajoId, anho, mes, cbu));
    }
    public LegajoBancoException(Long legajobancoId) {
        super(MessageFormat.format("Cannot find LegajoBancoEntity {0}", legajobancoId));
    }
    public LegajoBancoException(Long legajoId, Integer anho, Integer mes) {
        super(MessageFormat.format("Cannot find LegajoBancoEntity {0}/{1}/{2}", legajoId, anho, mes));
    }
}
