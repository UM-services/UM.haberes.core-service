package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionDocente;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionDocenteRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionDocenteEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.repository.JpaCargoLiquidacionDocenteRepository;

@Component
@RequiredArgsConstructor
public class JpaCargoLiquidacionDocenteRepositoryAdapter implements CargoLiquidacionDocenteRepository {
    private final JpaCargoLiquidacionDocenteRepository repository;
    @Override public List<CargoLiquidacionDocente> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream().map(this::toDomain).toList();
    }

    private CargoLiquidacionDocente toDomain(CargoLiquidacionDocenteEntity e) {
        if (e == null) return null;
        return CargoLiquidacionDocente.builder()
                .uniqueId(e.getUniqueId())
                .legajoId(e.getLegajoId())
                .anho(e.getAnho())
                .mes(e.getMes())
                .build();
    }
}
