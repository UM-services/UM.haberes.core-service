package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.AfipConceptoSueldoSearch;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.out.AfipConceptoSueldoRepository;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.mapper.AfipConceptoSueldoMapper;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.repository.JpaAfipConceptoSueldoRepository;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.repository.JpaAfipConceptoSueldoSearchRepository;

@Component
@RequiredArgsConstructor
public class AfipConceptoSueldoRepositoryAdapter implements AfipConceptoSueldoRepository {
    private final JpaAfipConceptoSueldoRepository repository;
    private final JpaAfipConceptoSueldoSearchRepository searchRepository;
    private final AfipConceptoSueldoMapper mapper;

    @Override
    public Optional<um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.AfipConceptoSueldo> findByAfipConceptoSueldoId(Long id) {
        return repository.findByAfipConceptoSueldoId(id).map(mapper::toDomain);
    }

    @Override
    public List<AfipConceptoSueldoSearch> findAllByAsignadoAndConditions(List<String> conditions) {
        return searchRepository.findAllByAsignadoAndConditions(conditions).stream()
                .map(e -> AfipConceptoSueldoSearch.builder().afipConceptoSueldoId(e.getAfipConceptoSueldoId())
                        .descripcion(e.getDescripcion()).asignado(e.getAsignado()).search(e.getSearch()).build())
                .toList();
    }
}
