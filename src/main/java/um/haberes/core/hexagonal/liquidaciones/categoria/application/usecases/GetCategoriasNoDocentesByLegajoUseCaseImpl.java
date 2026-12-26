package um.haberes.core.hexagonal.liquidaciones.categoria.application.usecases;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CargoLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out.CargoLiquidacionCategoriaGateway;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasNoDocentesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out.CategoriaRepository;

@Component
@RequiredArgsConstructor
public class GetCategoriasNoDocentesByLegajoUseCaseImpl implements GetCategoriasNoDocentesByLegajoUseCase {

    private final CategoriaRepository categoriaRepository;
    private final CargoLiquidacionCategoriaGateway cargoLiquidacionGateway;

    @Override
    public List<Categoria> getCategoriasNoDocentesByLegajo(Long legajoId, Integer anho, Integer mes) {
        List<Integer> noDocenteIds = categoriaRepository.findAllByNoDocente((byte) 1).stream()
                .map(Categoria::getCategoriaId)
                .filter(Objects::nonNull)
                .toList();
        if (noDocenteIds.isEmpty()) {
            return List.of();
        }
        List<Integer> categoriaIds = cargoLiquidacionGateway.porLegajo(legajoId, anho, mes).stream()
                .map(CargoLiquidacionView::categoriaId)
                .filter(noDocenteIds::contains)
                .distinct()
                .toList();
        if (categoriaIds.isEmpty()) {
            return List.of();
        }
        return categoriaRepository.findAllByCategoriaIdIn(categoriaIds);
    }
}
