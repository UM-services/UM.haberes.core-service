package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.AsignadoCategoria;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out.AsignadoCategoriaRepository;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.entity.AsignadoCategoriaEntity;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.repository.JpaAsignadoCategoriaRepository;

@Component
@RequiredArgsConstructor
public class JpaAsignadoCategoriaRepositoryAdapter implements AsignadoCategoriaRepository {
    private final JpaAsignadoCategoriaRepository repository;
    @Override public List<AsignadoCategoria> findAllByDependenciaIdAndCategoriaId(Integer dependenciaId, Integer categoriaId) {
        return repository.findAllByDependenciaIdAndCategoriaId(dependenciaId, categoriaId, Sort.by("periodoHasta").descending().and(Sort.by("legajoId"))).stream().map(this::toDomain).toList();
    }

    private AsignadoCategoria toDomain(AsignadoCategoriaEntity e) {
        if (e == null) return null;
        return AsignadoCategoria.builder()
                .uniqueId(e.getUniqueId())
                .legajoId(e.getLegajoId())
                .dependenciaId(e.getDependenciaId())
                .categoriaId(e.getCategoriaId())
                .periodoDesde(e.getPeriodoDesde())
                .periodoHasta(e.getPeriodoHasta())
                .basicoDesde(e.getBasicoDesde())
                .basicoHasta(e.getBasicoHasta())
                .build();
    }
}
