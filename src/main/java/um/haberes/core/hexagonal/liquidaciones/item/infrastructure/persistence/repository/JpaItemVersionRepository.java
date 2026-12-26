package um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.entity.ItemVersionEntity;

public interface JpaItemVersionRepository extends JpaRepository<ItemVersionEntity, Long> {
}
