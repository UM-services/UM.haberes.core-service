package um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.TotalItem;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.out.TotalItemRepository;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.entity.TotalItemEntity;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.repository.JpaTotalItemRepository;

@Component
@RequiredArgsConstructor
public class JpaTotalItemRepositoryAdapter implements TotalItemRepository {
    private final JpaTotalItemRepository repository;
    @Override public List<TotalItem> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream().map(this::toDomain).toList();
    }
    @Override public Optional<TotalItem> findByAnhoAndMesAndCodigoId(Integer anho, Integer mes, Integer codigoId) {
        return repository.findByAnhoAndMesAndCodigoId(anho, mes, codigoId).map(this::toDomain);
    }

    private TotalItem toDomain(TotalItemEntity e) {
        if (e == null) return null;
        return TotalItem.builder()
                .uniqueId(e.getUniqueId())
                .anho(e.getAnho())
                .mes(e.getMes())
                .codigoId(e.getCodigoId())
                .total(e.getTotal())
                .build();
    }
}
