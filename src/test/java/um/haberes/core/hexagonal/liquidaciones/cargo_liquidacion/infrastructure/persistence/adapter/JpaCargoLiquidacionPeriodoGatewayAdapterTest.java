package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionPeriodoView;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionPeriodoEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.repository.JpaCargoLiquidacionPeriodoRepository;

@ExtendWith(MockitoExtension.class)
class JpaCargoLiquidacionPeriodoGatewayAdapterTest {

    @Mock
    private JpaCargoLiquidacionPeriodoRepository jpaCargoLiquidacionPeriodoRepository;

    @InjectMocks
    private JpaCargoLiquidacionPeriodoGatewayAdapter adapter;

    @Test
    void restoPorLegajoMapeaTodosLosCamposDeLaVista() {
        CargoLiquidacionPeriodoEntity entity = new CargoLiquidacionPeriodoEntity();
        entity.setCargoLiquidacionId(10L);
        entity.setLegajoId(100L);
        entity.setAnho(2026);
        entity.setMes(11);
        entity.setDependenciaId(3);
        entity.setFechaDesde(OffsetDateTime.of(2026, 11, 1, 0, 0, 0, 0, ZoneOffset.UTC));
        entity.setFechaHasta(OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC));
        entity.setCategoriaId(801);
        entity.setCategoriaNombre("AUXILIAR");
        entity.setCategoriaBasico(new BigDecimal("9.50"));
        entity.setJornada(1);
        entity.setPresentismo(100);
        entity.setAsignacionEspecialPermanente(new BigDecimal("2.00"));
        entity.setSituacion("A");
        entity.setPeriodo(202611L);
        when(jpaCargoLiquidacionPeriodoRepository.findAllByLegajoIdAndCategoriaIdAndPeriodoGreaterThanEqual(100L, 801, 202611L))
                .thenReturn(List.of(entity));

        List<CargoLiquidacionPeriodoView> result = adapter.restoPorLegajo(100L, 2026, 11, 801);

        assertThat(result).hasSize(1);
        CargoLiquidacionPeriodoView view = result.get(0);
        assertThat(view.getCargoLiquidacionId()).isEqualTo(10L);
        assertThat(view.getLegajoId()).isEqualTo(100L);
        assertThat(view.getCategoriaId()).isEqualTo(801);
        assertThat(view.getCategoriaBasico()).isEqualByComparingTo("9.50");
        assertThat(view.getAsignacionEspecialPermanente()).isEqualByComparingTo("2.00");
        assertThat(view.getPeriodo()).isEqualTo(202611L);
    }
}
