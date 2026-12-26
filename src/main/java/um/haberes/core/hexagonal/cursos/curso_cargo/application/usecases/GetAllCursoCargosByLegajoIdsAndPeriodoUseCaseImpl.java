package um.haberes.core.hexagonal.cursos.curso_cargo.application.usecases;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByLegajoIdsAndPeriodoUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.out.CursoCargoRepository;

@Component
@RequiredArgsConstructor
public class GetAllCursoCargosByLegajoIdsAndPeriodoUseCaseImpl implements GetAllCursoCargosByLegajoIdsAndPeriodoUseCase {
    private final CursoCargoRepository repository;
    @Override
    public List<CursoCargo> getAllCursoCargosByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes) {
        if (legajoIds == null || legajoIds.isEmpty()) return List.of();
        return repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes);
    }
}
