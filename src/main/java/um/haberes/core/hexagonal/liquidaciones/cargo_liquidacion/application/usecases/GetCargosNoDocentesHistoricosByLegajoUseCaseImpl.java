package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.usecases;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargosNoDocentesHistoricosByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CategoriaGeneracionGateway;

@Component
@RequiredArgsConstructor
public class GetCargosNoDocentesHistoricosByLegajoUseCaseImpl implements GetCargosNoDocentesHistoricosByLegajoUseCase {

    private final CargoLiquidacionRepository cargoLiquidacionRepository;
    private final CategoriaGeneracionGateway categoriaGateway;

    @Override
    public List<CargoLiquidacion> getCargosNoDocentesHistoricosByLegajo(Long legajoId) {
        List<Integer> categoriaIds = categoriaGateway.noDocentes().stream()
                .map(CategoriaLiquidacion::getCategoriaId)
                .collect(Collectors.toList());
        return cargoLiquidacionRepository.findAllByLegajoIdAndCategoriaIdInAndCategoriaBasicoGreaterThan(legajoId,
                categoriaIds, BigDecimal.ZERO);
    }
}
