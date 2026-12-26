package um.haberes.core.hexagonal.personas.persona.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByCursoIdsUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByPeriodoAndDesarraigoUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByPeriodoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.CursoCargoRepository;

@Component
@RequiredArgsConstructor
public class PersonaCursoCargoQueryAdapter implements CursoCargoRepository {
    private final GetAllCursoCargosByPeriodoUseCase periodoUseCase;
    private final GetAllCursoCargosByPeriodoAndDesarraigoUseCase desarraigoUseCase;
    private final GetAllCursoCargosByCursoIdsUseCase cursoIdsUseCase;

    @Override
    public List<Long> findLegajoIdsByAnhoAndMes(Integer anho, Integer mes) {
        return periodoUseCase.getAllCursoCargosByPeriodo(anho, mes).stream()
                .map(cursoCargo -> cursoCargo.getLegajoId()).toList();
    }

    @Override
    public List<Long> findLegajoIdsByAnhoAndMesAndDesarraigo(Integer anho, Integer mes, Byte desarraigo) {
        return desarraigoUseCase.getAllCursoCargosByPeriodoAndDesarraigo(anho, mes, desarraigo).stream()
                .map(cursoCargo -> cursoCargo.getLegajoId()).toList();
    }

    @Override
    public List<Long> findLegajoIdsByCursoIds(List<Long> cursoIds) {
        return cursoIdsUseCase.getAllCursoCargosByCursoIds(cursoIds).stream()
                .map(cursoCargo -> cursoCargo.getLegajoId()).toList();
    }
}
