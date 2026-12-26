package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionPeriodoView;

public interface CargoLiquidacionPeriodoGateway {

    List<CargoLiquidacionPeriodoView> restoPorLegajo(Long legajoId, Integer anho, Integer mes, Integer categoriaId);
}
