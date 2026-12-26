package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.CargoLiquidacionQueryPort;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.ItemQueryPort;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.LiquidacionQueryPort;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.PersonaQueryPort;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesDocentesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesNoDocentesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByPeriodoAndLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByDependenciaUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QueryAdaptersTest {
    @Mock private GetPersonaByLegajoUseCase personaUseCase;
    @Mock private GetLiquidacionByUniqueKeyUseCase uniqueKeyUseCase;
    @Mock private GetLiquidacionesByDependenciaUseCase dependenciaUseCase;
    @Mock private GetCargoLiquidacionesDocentesByLegajoUseCase docentesUseCase;
    @Mock private GetCargoLiquidacionesNoDocentesByLegajoUseCase noDocentesUseCase;
    @Mock private GetItemsByPeriodoAndLegajoUseCase itemsUseCase;
    @InjectMocks private BonoPersonaQueryAdapter personaAdapter;
    @InjectMocks private BonoLiquidacionQueryAdapter liquidacionAdapter;
    @InjectMocks private BonoCargoLiquidacionQueryAdapter cargoAdapter;
    @InjectMocks private BonoItemQueryAdapter itemAdapter;

    @Test void personaConDependencia() {
        when(personaUseCase.getPersonaByLegajo(12345L)).thenReturn(Optional.of(
                Persona.builder().legajoId(12345L).dependenciaId(7).build()));
        assertThat(personaAdapter.findDependenciaIdByLegajoId(12345L)).contains(7);
    }
    @Test void personaInexistenteEsDependenciaFaltante() {
        when(personaUseCase.getPersonaByLegajo(12345L)).thenReturn(Optional.empty());
        assertThat(personaAdapter.findDependenciaIdByLegajoId(12345L)).isEmpty();
    }
    @Test void liquidacionExiste() {
        when(uniqueKeyUseCase.getLiquidacionByUniqueKey(12345L, 2026, 8))
                .thenReturn(Optional.of(Liquidacion.builder().build()));
        assertThat(liquidacionAdapter.existsByLegajoIdAndAnhoAndMes(12345L, 2026, 8)).isTrue();
    }
    @Test void liquidacionInexistente() {
        when(uniqueKeyUseCase.getLiquidacionByUniqueKey(12345L, 2026, 8)).thenReturn(Optional.empty());
        assertThat(liquidacionAdapter.existsByLegajoIdAndAnhoAndMes(12345L, 2026, 8)).isFalse();
    }
    @Test void basicoCargosDocentesYNoDocentes() {
        when(docentesUseCase.getCargosDocentesByLegajo(1L, 2026, 11)).thenReturn(List.of(
                CargoLiquidacion.builder().categoriaBasico(new BigDecimal("10.00")).build()));
        when(noDocentesUseCase.getCargosNoDocentesByLegajo(1L, 2026, 11)).thenReturn(List.of(
                CargoLiquidacion.builder().categoriaBasico(new BigDecimal("20.00")).build()));
        assertThat(cargoAdapter.findBasicoCargosDocentesByLegajoAndPeriodo(1L, 2026, 11))
                .containsExactly(new BigDecimal("10.00"));
        assertThat(cargoAdapter.findBasicoCargosNoDocentesByLegajoAndPeriodo(1L, 2026, 11))
                .containsExactly(new BigDecimal("20.00"));
    }
    @Test void itemExiste() {
        when(itemsUseCase.getItemsByPeriodoAndLegajo(2026, 8, 1L, 1)).thenReturn(List.of(
                um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item.builder().build()));
        assertThat(itemAdapter.existsByLegajoIdAndAnhoAndMes(1L, 2026, 8)).isTrue();
    }
    @Test void liquidacionPorDependencia() {
        when(dependenciaUseCase.getLiquidacionesByDependencia(3, 2026, 8, "T")).thenReturn(List.of(
                Liquidacion.builder().legajoId(1L).build(), Liquidacion.builder().legajoId(1L).build(),
                Liquidacion.builder().legajoId(2L).build()));
        assertThat(liquidacionAdapter.findLegajoIdsByDependencia(3, 2026, 8, "T")).containsExactly(1L, 2L);
    }
}
