package um.haberes.core.hexagonal.cursos.curso.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso.domain.ports.out.CursoCargoIdsGateway;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByPeriodoUseCase;

@Component
@RequiredArgsConstructor
public class CursoCargoIdsGatewayAdapter implements CursoCargoIdsGateway {

    private final GetAllCursoCargosByPeriodoUseCase getAllCursoCargosByPeriodoUseCase;

    @Override
    public List<Long> cursoIdsPorPeriodo(Integer anho, Integer mes) {
        return getAllCursoCargosByPeriodoUseCase.getAllCursoCargosByPeriodo(anho, mes).stream()
                .map(cursoCargo -> cursoCargo.getCursoId())
                .toList();
    }
}
