package um.haberes.core.hexagonal.liquidaciones.categoria.application.exception;

import java.text.MessageFormat;

public class CategoriaPeriodoException extends RuntimeException {
    private static final long serialVersionUID = 1933079115982958394L;
    public CategoriaPeriodoException(Integer categoriaId, Integer anho, Integer mes) {
        super(MessageFormat.format("Cannot find CategoriaPeriodoEntity {0}/{1}/{2}", categoriaId, anho, mes));
    }
    public CategoriaPeriodoException(Long categoriaperiodoId) {
        super(MessageFormat.format("Cannot find CategoriaPeriodoEntity {0}", categoriaperiodoId));
    }
}
