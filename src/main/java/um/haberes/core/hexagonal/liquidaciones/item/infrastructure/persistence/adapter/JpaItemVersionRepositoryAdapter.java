package um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.ItemVersion;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.out.ItemVersionRepository;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.entity.ItemVersionEntity;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.repository.JpaItemVersionRepository;

@Component
@RequiredArgsConstructor
public class JpaItemVersionRepositoryAdapter implements ItemVersionRepository {
    private final JpaItemVersionRepository repository;

    @Override
    public ItemVersion save(ItemVersion itemVersion) {
        return toDomain(repository.save(toEntity(itemVersion)));
    }

    @Override
    public List<ItemVersion> saveAll(List<ItemVersion> itemVersions) {
        return repository.saveAll(itemVersions.stream().map(this::toEntity).toList()).stream().map(this::toDomain).toList();
    }

    private ItemVersionEntity toEntity(ItemVersion d) {
        if (d == null) return null;
        return new ItemVersionEntity(null, d.getLegajoId(), d.getAnho(), d.getMes(), d.getCodigoId(),
                d.getCodigoNombre(), d.getImporte());
    }

    private ItemVersion toDomain(ItemVersionEntity e) {
        if (e == null) return null;
        return ItemVersion.builder().itemVersionId(e.getItemVersionId()).legajoId(e.getLegajoId())
                .anho(e.getAnho()).mes(e.getMes()).codigoId(e.getCodigoId()).codigoNombre(e.getCodigoNombre())
                .importe(e.getImporte()).build();
    }
}
