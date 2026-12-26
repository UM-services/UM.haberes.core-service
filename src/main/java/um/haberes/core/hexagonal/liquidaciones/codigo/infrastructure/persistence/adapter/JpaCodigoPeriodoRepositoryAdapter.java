package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.out.CodigoPeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.repository.JpaCodigoPeriodoRepository;

@Component
@RequiredArgsConstructor
public class JpaCodigoPeriodoRepositoryAdapter implements CodigoPeriodoRepository {
    private final JpaCodigoPeriodoRepository repository;

    @Override
    public List<Integer> findCodigoIdsByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream().map(e -> e.getCodigoId()).toList();
    }
}
