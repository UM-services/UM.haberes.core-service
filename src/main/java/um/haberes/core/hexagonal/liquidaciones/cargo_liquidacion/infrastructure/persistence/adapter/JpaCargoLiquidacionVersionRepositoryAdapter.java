package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionVersion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionVersionRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionVersionEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.repository.JpaCargoLiquidacionVersionRepository;

@Component
@RequiredArgsConstructor
public class JpaCargoLiquidacionVersionRepositoryAdapter implements CargoLiquidacionVersionRepository {
    private final JpaCargoLiquidacionVersionRepository repository;

    @Override
    public CargoLiquidacionVersion save(CargoLiquidacionVersion cargoLiquidacionVersion) {
        return toDomain(repository.save(toEntity(cargoLiquidacionVersion)));
    }

    @Override
    public List<CargoLiquidacionVersion> saveAll(List<CargoLiquidacionVersion> cargoLiquidacionVersions) {
        return repository.saveAll(cargoLiquidacionVersions.stream().map(this::toEntity).toList()).stream()
                .map(this::toDomain).toList();
    }

    @Override
    public Optional<CargoLiquidacionVersion> findLastVersion(Long legajoId, Integer anho, Integer mes) {
        return repository.findTopByLegajoIdAndAnhoAndMesOrderByVersionDesc(legajoId, anho, mes).map(this::toDomain);
    }

    private CargoLiquidacionVersionEntity toEntity(CargoLiquidacionVersion d) {
        if (d == null) return null;
        return new CargoLiquidacionVersionEntity(null, d.getLegajoId(), d.getAnho(), d.getMes(), d.getVersion(),
                d.getDependenciaId(), d.getFechaDesde(), d.getFechaHasta(), d.getCategoriaId(), d.getBasico(),
                d.getEstadoDocente(), d.getHorasJornada(), d.getJornada(), d.getPresentismo(), d.getSituacion());
    }

    private CargoLiquidacionVersion toDomain(CargoLiquidacionVersionEntity e) {
        if (e == null) return null;
        return CargoLiquidacionVersion.builder().cargoLiquidacionVersionId(e.getCargoLiquidacionVersionId())
                .legajoId(e.getLegajoId()).anho(e.getAnho()).mes(e.getMes()).version(e.getVersion())
                .dependenciaId(e.getDependenciaId()).fechaDesde(e.getFechaDesde()).fechaHasta(e.getFechaHasta())
                .categoriaId(e.getCategoriaId()).basico(e.getBasico()).estadoDocente(e.getEstadoDocente())
                .horasJornada(e.getHorasJornada()).jornada(e.getJornada()).presentismo(e.getPresentismo())
                .situacion(e.getSituacion()).build();
    }
}
