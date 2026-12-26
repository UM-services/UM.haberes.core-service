package um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.etec.hora_escala.domain.model.CursoHorasEtec;

public interface CursosHorasEtecGateway {

    List<CursoHorasEtec> porLegajoYPeriodo(Long legajoId, Integer anho, Integer mes);
}
