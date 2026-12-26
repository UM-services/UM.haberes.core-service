package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionNoDocente;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionNoDocenteRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionNoDocenteEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.repository.JpaCargoLiquidacionNoDocenteRepository;

@Component
@RequiredArgsConstructor
public class JpaCargoLiquidacionNoDocenteRepositoryAdapter implements CargoLiquidacionNoDocenteRepository {
    private final JpaCargoLiquidacionNoDocenteRepository repository;
    @Override public List<CargoLiquidacionNoDocente> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream().map(this::toDomain).toList();
    }

    private CargoLiquidacionNoDocente toDomain(CargoLiquidacionNoDocenteEntity e) {
        if (e == null) return null;
        return CargoLiquidacionNoDocente.builder()
                .uniqueId(e.getUniqueId())
                .legajoId(e.getLegajoId())
                .anho(e.getAnho())
                .mes(e.getMes())
                .build();
    }
}
