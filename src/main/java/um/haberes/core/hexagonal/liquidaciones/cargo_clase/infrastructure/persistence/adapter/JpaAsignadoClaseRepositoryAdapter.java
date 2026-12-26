package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.AsignadoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.AsignadoClaseRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.AsignadoClaseEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository.JpaAsignadoClaseRepository;

@Component
@RequiredArgsConstructor
public class JpaAsignadoClaseRepositoryAdapter implements AsignadoClaseRepository {
    private final JpaAsignadoClaseRepository repository;
    @Override public List<AsignadoClase> findAllByDependenciaIdAndCargoClaseId(Integer dependenciaId, Long cargoClaseId) {
        return repository.findAllByDependenciaIdAndCargoClaseId(dependenciaId, cargoClaseId, Sort.by("periodoHasta").descending().and(Sort.by("legajoId"))).stream().map(this::toDomain).toList();
    }

    private AsignadoClase toDomain(AsignadoClaseEntity e) {
        if (e == null) return null;
        return AsignadoClase.builder()
                .uniqueId(e.getUniqueId())
                .legajoId(e.getLegajoId())
                .dependenciaId(e.getDependenciaId())
                .cargoClaseId(e.getCargoClaseId())
                .periodoDesde(e.getPeriodoDesde())
                .periodoHasta(e.getPeriodoHasta())
                .basicoDesde(e.getBasicoDesde())
                .basicoHasta(e.getBasicoHasta())
                .build();
    }
}
