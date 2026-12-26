package um.haberes.core.hexagonal.personas.persona.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargosByLegajosAndCategoriasAndPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasNoDocentesUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.NoDocentesOrigenGateway;

@Component
@RequiredArgsConstructor
public class NoDocentesOrigenGatewayAdapter implements NoDocentesOrigenGateway {

    private final GetCategoriasNoDocentesUseCase getCategoriasNoDocentesUseCase;
    private final GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;
    private final GetCargosByLegajosAndCategoriasAndPeriodoUseCase getCargosByLegajosAndCategoriasAndPeriodoUseCase;

    @Override
    public List<Integer> categoriaIdsNoDocentes() {
        return getCategoriasNoDocentesUseCase.getCategoriasNoDocentes().stream()
                .map(categoria -> categoria.getCategoriaId())
                .toList();
    }

    @Override
    public List<Long> legajoIdsLiquidados(Integer anho, Integer mes) {
        return getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes, 0).stream()
                .map(liquidacion -> liquidacion.getLegajoId())
                .toList();
    }

    @Override
    public List<Long> legajoIdsConCargos(List<Long> legajoIds, List<Integer> categoriaIds, Integer anho,
            Integer mes) {
        return getCargosByLegajosAndCategoriasAndPeriodoUseCase
                .getCargosByLegajosAndCategoriasAndPeriodo(legajoIds, categoriaIds, anho, mes).stream()
                .map(cargo -> cargo.getLegajoId())
                .toList();
    }
}
