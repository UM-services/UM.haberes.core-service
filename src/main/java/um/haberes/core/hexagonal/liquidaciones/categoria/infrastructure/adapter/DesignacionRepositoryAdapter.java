package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out.DesignacionRepository;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.in.GetDesignacionUseCase;

@Component
@RequiredArgsConstructor
public class DesignacionRepositoryAdapter implements DesignacionRepository {
    private final GetDesignacionUseCase getDesignacionUseCase;

    @Override
    public List<Integer> findCategoriaIdsAsignadas() {
        return getDesignacionUseCase.categoriasAsignadas();
    }
}
