package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.CargoLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;

@ExtendWith(MockitoExtension.class)
class CargoLiquidacionGeneralGatewayAdapterTest {

    @Mock
    private GetCargoLiquidacionesByLegajoUseCase useCase;

    @InjectMocks
    private CargoLiquidacionGeneralGatewayAdapter adapter;

    @Test
    void mapeaCargosDeLegajoYPeriodo() {
        CargoLiquidacion cargo = cargo();
        when(useCase.getCargosByLegajo(54L, 2026, 11)).thenReturn(List.of(cargo));
        when(useCase.getCargosByPeriodo(2026, 11)).thenReturn(List.of(cargo));

        assertView(adapter.porLegajo(54L, 2026, 11).getFirst());
        assertView(adapter.porPeriodo(2026, 11).getFirst());
    }

    private void assertView(CargoLiquidacionView view) {
        assertThat(view.cargoLiquidacionId()).isEqualTo(7L);
        assertThat(view.legajoId()).isEqualTo(54L);
        assertThat(view.dependenciaId()).isEqualTo(10);
        assertThat(view.dependenciaAcronimo()).isEqualTo("SEA");
        assertThat(view.fechaDesde()).isEqualTo(OffsetDateTime.parse("2026-11-01T00:00:00Z"));
        assertThat(view.fechaHasta()).isEqualTo(OffsetDateTime.parse("2026-11-30T00:00:00Z"));
        assertThat(view.categoriaId()).isEqualTo(3);
        assertThat(view.categoriaNombre()).isEqualTo("PROFESOR");
        assertThat(view.categoriaBasico()).isEqualByComparingTo("100.00");
        assertThat(view.estadoDocente()).isEqualByComparingTo("1.50");
        assertThat(view.horasJornada()).isEqualByComparingTo("8.00");
        assertThat(view.jornada()).isEqualTo(1);
        assertThat(view.presentismo()).isEqualTo(2);
        assertThat(view.situacion()).isEqualTo("A");
        assertThat(view.docente()).isTrue();
    }

    private CargoLiquidacion cargo() {
        return CargoLiquidacion.builder()
                .cargoLiquidacionId(7L).legajoId(54L).dependenciaId(10)
                .fechaDesde(OffsetDateTime.parse("2026-11-01T00:00:00Z"))
                .fechaHasta(OffsetDateTime.parse("2026-11-30T00:00:00Z"))
                .categoriaId(3).categoriaNombre("PROFESOR").categoriaBasico(new BigDecimal("100.00"))
                .estadoDocente(new BigDecimal("1.50")).horasJornada(new BigDecimal("8.00"))
                .jornada(1).presentismo(2).situacion("A")
                .dependencia(CargoLiquidacion.DependenciaDatos.builder().acronimo("SEA").build())
                .categoria(CategoriaLiquidacion.builder().categoriaId(3).docente((byte) 1).build())
                .build();
    }
}
