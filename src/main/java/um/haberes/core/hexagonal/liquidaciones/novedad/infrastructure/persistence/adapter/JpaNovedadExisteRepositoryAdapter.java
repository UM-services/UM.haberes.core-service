package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadExiste;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.NovedadExisteRepository;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.repository.JpaNovedadExisteRepository;

@Component
@RequiredArgsConstructor
public class JpaNovedadExisteRepositoryAdapter implements NovedadExisteRepository {
    private final JpaNovedadExisteRepository repository;

    @Override
    public List<NovedadExiste> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream()
                .map(e -> NovedadExiste.builder().uniqueId(e.getUniqueId()).legajoId(e.getLegajoId())
                        .anho(e.getAnho()).mes(e.getMes()).build())
                .toList();
    }
}
