package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.CargoLiquidacionQueryPort;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesDocentesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesNoDocentesByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class BonoCargoLiquidacionQueryAdapter implements CargoLiquidacionQueryPort {
    private final GetCargoLiquidacionesDocentesByLegajoUseCase docentesUseCase;
    private final GetCargoLiquidacionesNoDocentesByLegajoUseCase noDocentesUseCase;

    @Override
    public List<BigDecimal> findBasicoCargosDocentesByLegajoAndPeriodo(Long legajoId, Integer anho, Integer mes) {
        return docentesUseCase.getCargosDocentesByLegajo(legajoId, anho, mes).stream()
                .map(cargo -> cargo.getCategoriaBasico()).toList();
    }

    @Override
    public List<BigDecimal> findBasicoCargosNoDocentesByLegajoAndPeriodo(Long legajoId, Integer anho, Integer mes) {
        return noDocentesUseCase.getCargosNoDocentesByLegajo(legajoId, anho, mes).stream()
                .map(cargo -> cargo.getCategoriaBasico()).toList();
    }
}
