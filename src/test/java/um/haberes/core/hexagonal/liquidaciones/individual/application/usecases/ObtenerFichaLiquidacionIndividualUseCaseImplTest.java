package um.haberes.core.hexagonal.liquidaciones.individual.application.usecases;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.AntiguedadGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.AntiguedadView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.CargoLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.CargoLiquidacionGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.CargoClaseGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.CargoConClaseView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.ControlPeriodoGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.ControlView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.ItemView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.ItemGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.LiquidacionGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.LiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.NovedadView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.NovedadGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.PersonaView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.PersonaGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.application.service.LiquidacionIndividualReglas;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.AccionesLiquidacionIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.FichaLiquidacionIndividual;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ObtenerFichaLiquidacionIndividualUseCaseImplTest {

    private static final Long LEGAJO = 1001L;

    private static final Integer ANHO = 2026;

    private static final Integer MES = 11;

    @Mock
    private PersonaGateway personaGateway;

    @Mock
    private ControlPeriodoGateway controlCrossSlice;

    @Mock
    private LiquidacionGateway liquidacionCrossSlice;

    @Mock
    private AntiguedadGateway antiguedadGateway;

    @Mock
    private CargoLiquidacionGateway cargoLiquidacionGateway;

    @Mock
    private CargoClaseGateway cargoClaseCrossSlice;

    @Mock
    private NovedadGateway novedadCrossSlice;

    @Mock
    private ItemGateway itemGateway;

    @Mock
    private LiquidacionIndividualReglas reglas;

    @InjectMocks
    private ObtenerFichaLiquidacionIndividualUseCaseImpl useCase;

    @Test
    void legajoInexistenteDevuelveVacio() {
        when(personaGateway.porLegajo(LEGAJO)).thenReturn(Optional.empty());

        assertThat(useCase.obtener(LEGAJO, ANHO, MES)).isEmpty();

        verify(controlCrossSlice, never()).porPeriodo(ANHO, MES);
        verify(liquidacionCrossSlice, never()).porClaveUnica(LEGAJO, ANHO, MES);
    }

    @Test
    void fichaSeparaCargosDocentesYNoDocentesYComponeBloques() {
        when(personaGateway.porLegajo(LEGAJO)).thenReturn(Optional.of(persona()));
        when(controlCrossSlice.porPeriodo(ANHO, MES)).thenReturn(Optional.of(
                new ControlView(88L, ANHO, MES, 1)));
        when(liquidacionCrossSlice.porClaveUnica(LEGAJO, ANHO, MES)).thenReturn(Optional.empty());
        when(antiguedadGateway.porLegajo(LEGAJO, ANHO, MES))
                .thenReturn(new AntiguedadView(192, 0, 6, new BigDecimal("1.85"), BigDecimal.ONE));
        when(cargoLiquidacionGateway.porLegajo(LEGAJO, ANHO, MES))
                .thenReturn(List.of(cargo(true), cargo(false)));
        when(cargoClaseCrossSlice.porLegajo(LEGAJO, ANHO, MES))
                .thenReturn(List.of(new CargoConClaseView(5L, ANHO, MES, "ANALISIS I - MATEMATICA", "FING",
                        "CENTRAL", 202608L, 202612L, 6, new BigDecimal("15000.00"))));
        when(novedadCrossSlice.porLegajo(LEGAJO, ANHO, MES))
                .thenReturn(List.of(new NovedadView(77L, 16, "PRESENTISMO", BigDecimal.ZERO, "N", null, null)));
        when(itemGateway.porLegajo(LEGAJO, ANHO, MES))
                .thenReturn(List.of(new ItemView(1L, 1, "BASICO", new BigDecimal("900000.00"))));
        when(reglas.acciones(Optional.empty(), true))
                .thenReturn(new AccionesLiquidacionIndividual(true, true, false, true, false, null));

        FichaLiquidacionIndividual ficha = useCase.obtener(LEGAJO, ANHO, MES).orElseThrow();

        assertThat(ficha.cargosDocentes()).hasSize(1);
        assertThat(ficha.cargosNoDocentes()).hasSize(1);
        assertThat(ficha.cargosConClase()).hasSize(1);
        assertThat(ficha.novedades()).hasSize(1);
        assertThat(ficha.items()).hasSize(1);
        assertThat(ficha.control()).isNotNull();
        assertThat(ficha.liquidacion()).isNull();
        assertThat(ficha.acciones().puedeLiquidar()).isTrue();
    }

    private PersonaView persona() {
        return new PersonaView(LEGAJO, BigDecimal.TEN, "PEREZ", "ANA", 1, "S", 7, "B");
    }

    private CargoLiquidacionView cargo(boolean docente) {
        return new CargoLiquidacionView(1L, 1001L, 7, "FING", OffsetDateTime.now(), OffsetDateTime.now(), 1,
                "PROFESOR", BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, 1, 0, "A", docente);
    }
}
