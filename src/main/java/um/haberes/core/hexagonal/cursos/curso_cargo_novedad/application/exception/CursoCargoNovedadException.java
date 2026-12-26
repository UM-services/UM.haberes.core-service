package um.haberes.core.hexagonal.cursos.curso_cargo_novedad.application.exception;

import java.text.MessageFormat;

public class CursoCargoNovedadException extends RuntimeException {
    private static final long serialVersionUID = 4497397784430536170L;

    public CursoCargoNovedadException(Long cursoId, Integer anho, Integer mes, Integer cargoTipoId, Long legajoId) {
        super(MessageFormat.format("Cannot found CursoCargoNovedadEntity {0}/{1}/{2}/{3}/{4}", cursoId, anho, mes,
                cargoTipoId, legajoId));
    }
    public CursoCargoNovedadException(Long cursocargonovedadId) {
        super("Cannot found CursoCargoNovedadEntity " + cursocargonovedadId);
    }
    public CursoCargoNovedadException(Long legajoId, Long cursoId, Integer anho, Integer mes) {
        super(MessageFormat.format("Cannot found CursoCargoNovedadEntity {0}/{1}/{2}/{3}", legajoId, cursoId, anho, mes));
    }
}
