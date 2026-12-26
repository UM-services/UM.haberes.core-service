package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetallePeriodo;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClaseDetallePeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.CargoClaseDetallePeriodoEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository.JpaCargoClaseDetallePeriodoRepository;

@Component
@RequiredArgsConstructor
public class JpaCargoClaseDetallePeriodoRepositoryAdapter implements CargoClaseDetallePeriodoRepository {
    private final JpaCargoClaseDetallePeriodoRepository repository;
    @Override public List<CargoClaseDetallePeriodo> findAllByLiquidadoAndPeriodoGreaterThanEqual(Byte liquidado, Long periodo) {
        return repository.findAllByLiquidadoAndPeriodoGreaterThanEqual(liquidado, periodo).stream().map(this::toDomain).toList();
    }
    private CargoClaseDetallePeriodo toDomain(CargoClaseDetallePeriodoEntity e) {
        if (e == null) return null;
        return CargoClaseDetallePeriodo.builder().cargoClaseDetalleId(e.getCargoClaseDetalleId()).legajoId(e.getLegajoId())
                .anho(e.getAnho()).mes(e.getMes()).cargoClaseId(e.getCargoClaseId()).dependenciaId(e.getDependenciaId())
                .facultadId(e.getFacultadId()).geograficaId(e.getGeograficaId()).horas(e.getHoras())
                .valorHora(e.getValorHora()).cargoClasePeriodoId(e.getCargoClasePeriodoId()).liquidado(e.getLiquidado())
                .periodo(e.getPeriodo()).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
