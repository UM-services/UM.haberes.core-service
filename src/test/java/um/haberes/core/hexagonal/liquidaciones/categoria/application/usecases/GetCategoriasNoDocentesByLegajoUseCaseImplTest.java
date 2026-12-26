package um.haberes.core.hexagonal.liquidaciones.categoria.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CargoLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out.CargoLiquidacionCategoriaGateway;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class GetCategoriasNoDocentesByLegajoUseCaseImplTest {

    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private CargoLiquidacionCategoriaGateway cargoLiquidacionGateway;

    @InjectMocks
    private GetCategoriasNoDocentesByLegajoUseCaseImpl useCase;

    private static CargoLiquidacionView cargo(Integer categoriaId) {
        return new CargoLiquidacionView(1L, 1001L, 2, "DEP", null, null, categoriaId,
                "cat", null, null, null, 0, 0, null, false);
    }

    // protects=devuelve las categorías no docentes que el legajo tiene en sus cargos del período; fails_when=incluye categorías docentes o pierde una no docente usada; no_claim=no prueba el orden de la respuesta
    @Test
    void devuelveSoloLasCategoriasNoDocentesConCargo() {
        Categoria noDocente = Categoria.builder().categoriaId(10).noDocente((byte) 1).build();
        when(categoriaRepository.findAllByNoDocente((byte) 1)).thenReturn(List.of(noDocente));
        when(cargoLiquidacionGateway.porLegajo(1001L, 2026, 11))
                .thenReturn(List.of(cargo(10), cargo(99), cargo(10)));
        when(categoriaRepository.findAllByCategoriaIdIn(List.of(10))).thenReturn(List.of(noDocente));

        var result = useCase.getCategoriasNoDocentesByLegajo(1001L, 2026, 11);

        assertThat(result).containsExactly(noDocente);
    }

    // protects=no consulta cargos ni categorías si el catálogo no tiene no docentes; fails_when=se ejecuta una consulta innecesaria o devuelve categorías; no_claim=no prueba el caso de cargo sin categoría
    @Test
    void sinCategoriasNoDocentesNoConsultaCargos() {
        when(categoriaRepository.findAllByNoDocente((byte) 1)).thenReturn(List.of());

        assertThat(useCase.getCategoriasNoDocentesByLegajo(1001L, 2026, 11)).isEmpty();
        verify(cargoLiquidacionGateway, never()).porLegajo(1001L, 2026, 11);
        verify(categoriaRepository, never()).findAllByCategoriaIdIn(org.mockito.ArgumentMatchers.anyList());
    }
}
