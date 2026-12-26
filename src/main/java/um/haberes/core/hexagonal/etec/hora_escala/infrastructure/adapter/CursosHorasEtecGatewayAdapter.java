package um.haberes.core.hexagonal.etec.hora_escala.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByLegajoUseCase;
import um.haberes.core.hexagonal.etec.hora_escala.domain.model.CursoHorasEtec;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out.CursosHorasEtecGateway;

@Component
@RequiredArgsConstructor
public class CursosHorasEtecGatewayAdapter implements CursosHorasEtecGateway {

    private final GetAllCursoCargosByLegajoUseCase getAllCursoCargosByLegajoUseCase;

    @Override
    public List<CursoHorasEtec> porLegajoYPeriodo(Long legajoId, Integer anho, Integer mes) {
        return getAllCursoCargosByLegajoUseCase
                .getAllCursoCargosByLegajo(legajoId, anho, mes).stream()
                .map(cursoCargo -> {
                    var curso = cursoCargo.getCurso();
                    return CursoHorasEtec.builder()
                            .legajoId(cursoCargo.getLegajoId())
                            .horasSemanales(cursoCargo.getHorasSemanales())
                            .facultadId(curso == null ? null : curso.getFacultadId())
                            .geograficaId(curso == null ? null : curso.getGeograficaId())
                            .cursoId(curso == null ? null : curso.getCursoId())
                            .build();
                })
                .toList();
    }
}
