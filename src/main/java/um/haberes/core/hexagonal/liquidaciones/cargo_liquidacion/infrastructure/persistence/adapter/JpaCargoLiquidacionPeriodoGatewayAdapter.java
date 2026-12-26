package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionPeriodoView;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionPeriodoGateway;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionPeriodoEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.repository.JpaCargoLiquidacionPeriodoRepository;

@Component
@RequiredArgsConstructor
public class JpaCargoLiquidacionPeriodoGatewayAdapter implements CargoLiquidacionPeriodoGateway {
    private final JpaCargoLiquidacionPeriodoRepository repository;

    @Override
    public List<CargoLiquidacionPeriodoView> restoPorLegajo(Long legajoId, Integer anho, Integer mes, Integer categoriaId) {
        return repository.findAllByLegajoIdAndCategoriaIdAndPeriodoGreaterThanEqual(
                legajoId, categoriaId, anho * 100L + mes).stream().map(this::view).toList();
    }

    private CargoLiquidacionPeriodoView view(CargoLiquidacionPeriodoEntity v) {
        return new CargoLiquidacionPeriodoView(v.getCargoLiquidacionId(), v.getLegajoId(), v.getAnho(), v.getMes(),
                v.getDependenciaId(), v.getFechaDesde(), v.getFechaHasta(), v.getCategoriaId(),
                v.getCategoriaNombre(), v.getCategoriaBasico(), v.getJornada(), v.getPresentismo(),
                v.getAsignacionEspecialPermanente(), v.getSituacion(), v.getPeriodo());
    }
}
