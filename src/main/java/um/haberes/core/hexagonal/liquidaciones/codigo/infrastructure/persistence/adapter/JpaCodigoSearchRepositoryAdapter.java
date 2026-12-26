package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.CodigoSearchResult;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.out.CodigoSearchRepository;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.repository.JpaCodigoSearchRepository;

@Component
@RequiredArgsConstructor
public class JpaCodigoSearchRepositoryAdapter implements CodigoSearchRepository {
    private final JpaCodigoSearchRepository repository;

    @Override
    public List<CodigoSearchResult> findBySearch(String chain) {
        return repository.findTop50BySearchLikeOrderByNombre("%" + chain + "%").stream()
                .map(e -> CodigoSearchResult.builder().codigoId(e.getCodigoId()).nombre(e.getNombre())
                        .docente(e.getDocente()).noDocente(e.getNoDocente()).search(e.getSearch()).build())
                .toList();
    }
}
