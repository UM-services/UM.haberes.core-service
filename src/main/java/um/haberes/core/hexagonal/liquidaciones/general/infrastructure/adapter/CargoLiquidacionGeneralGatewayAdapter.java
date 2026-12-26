package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.CargoLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out.CargoLiquidacionGateway;

@Component
@RequiredArgsConstructor
public class CargoLiquidacionGeneralGatewayAdapter implements CargoLiquidacionGateway {

    private final GetCargoLiquidacionesByLegajoUseCase cargoLiquidacionUseCase;

    @Override
    public List<CargoLiquidacionView> porLegajo(Long legajoId, Integer anho, Integer mes) {
        return cargoLiquidacionUseCase.getCargosByLegajo(legajoId, anho, mes).stream()
                .map(cargo -> {
                    String acronimo = cargo.getDependencia() == null ? null : cargo.getDependencia().getAcronimo();
                    var categoria = cargo.getCategoria();
                    boolean docente = categoria != null && categoria.getDocente() != null
                            && categoria.getDocente() == 1;
                    return new CargoLiquidacionView(cargo.getCargoLiquidacionId(), cargo.getLegajoId(),
                            cargo.getDependenciaId(), acronimo, cargo.getFechaDesde(), cargo.getFechaHasta(),
                            cargo.getCategoriaId(), cargo.getCategoriaNombre(), cargo.getCategoriaBasico(),
                            cargo.getEstadoDocente(), cargo.getHorasJornada(), cargo.getJornada(),
                            cargo.getPresentismo(), cargo.getSituacion(), docente);
                })
                .toList();
    }

    @Override
    public List<CargoLiquidacionView> porPeriodo(Integer anho, Integer mes) {
        return cargoLiquidacionUseCase.getCargosByPeriodo(anho, mes).stream()
                .map(cargo -> {
                    String acronimo = cargo.getDependencia() == null ? null : cargo.getDependencia().getAcronimo();
                    var categoria = cargo.getCategoria();
                    boolean docente = categoria != null && categoria.getDocente() != null
                            && categoria.getDocente() == 1;
                    return new CargoLiquidacionView(cargo.getCargoLiquidacionId(), cargo.getLegajoId(),
                            cargo.getDependenciaId(), acronimo, cargo.getFechaDesde(), cargo.getFechaHasta(),
                            cargo.getCategoriaId(), cargo.getCategoriaNombre(), cargo.getCategoriaBasico(),
                            cargo.getEstadoDocente(), cargo.getHorasJornada(), cargo.getJornada(),
                            cargo.getPresentismo(), cargo.getSituacion(), docente);
                })
                .toList();
    }
}
