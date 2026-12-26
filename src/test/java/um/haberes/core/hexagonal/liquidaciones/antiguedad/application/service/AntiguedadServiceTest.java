package um.haberes.core.hexagonal.liquidaciones.antiguedad.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.Antiguedad;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadLimite;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadView;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.PersonaAntiguedad;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadLimiteRepository;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadPeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadPersonaGateway;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadRepository;

@ExtendWith(MockitoExtension.class)
class AntiguedadServiceTest {

    @Mock private AntiguedadRepository repository;
    @Mock private AntiguedadPeriodoRepository antiguedadPeriodoRepository;
    @Mock private AntiguedadLimiteRepository antiguedadLimiteRepository;
    @Mock private AntiguedadPersonaGateway personaGateway;
    @InjectMocks private AntiguedadService service;

    private PersonaAntiguedad personaConAltaEtec(int anho, int mes) {
        return PersonaAntiguedad.builder()
                .legajoId(100L)
                .altaEtec(OffsetDateTime.of(anho, mes, 1, 0, 0, 0, 0, ZoneOffset.UTC))
                .build();
    }

    @Test
    void calculaMesesEtecDesdeElAltaHastaElPeriodo() {
        when(personaGateway.findByLegajoId(100L)).thenReturn(Optional.of(personaConAltaEtec(2025, 3)));
        when(repository.findByLegajoIdAndAnhoAndMes(100L, 2026, 5)).thenReturn(Optional.empty());
        when(repository.save(any(Antiguedad.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.calculate(100L, 2026, 5);

        ArgumentCaptor<Antiguedad> captor = ArgumentCaptor.forClass(Antiguedad.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getMesesEtec()).isEqualTo(14);
        assertThat(captor.getValue().getMesesDocentes()).isZero();
        assertThat(captor.getValue().getMesesAdministrativos()).isZero();
    }

    @Test
    void dejaMesesEtecEnCeroCuandoElPeriodoEsAnteriorAlAlta() {
        when(personaGateway.findByLegajoId(100L)).thenReturn(Optional.of(personaConAltaEtec(2026, 3)));
        when(repository.findByLegajoIdAndAnhoAndMes(100L, 2026, 1)).thenReturn(Optional.empty());
        when(repository.save(any(Antiguedad.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.calculate(100L, 2026, 1);

        ArgumentCaptor<Antiguedad> captor = ArgumentCaptor.forClass(Antiguedad.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getMesesEtec()).isZero();
    }

    @Test
    void calculaMesesAdministrativosDesdeElAltaAdministrativa() {
        PersonaAntiguedad persona = PersonaAntiguedad.builder()
                .legajoId(100L)
                .altaAdministrativa(OffsetDateTime.of(2024, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC))
                .ajusteAdministrativo(2)
                .build();
        when(personaGateway.findByLegajoId(100L)).thenReturn(Optional.of(persona));
        when(repository.findByLegajoIdAndAnhoAndMes(100L, 2025, 1)).thenReturn(Optional.empty());
        when(repository.save(any(Antiguedad.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.calculate(100L, 2025, 1);

        ArgumentCaptor<Antiguedad> captor = ArgumentCaptor.forClass(Antiguedad.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getMesesAdministrativos()).isEqualTo(14);
    }

    @Test
    void dejaMesesEtecEnCeroCuandoLaPersonaNoTieneAltaEtec() {
        when(personaGateway.findByLegajoId(100L)).thenReturn(Optional.of(PersonaAntiguedad.builder().legajoId(100L).build()));
        when(repository.findByLegajoIdAndAnhoAndMes(100L, 2026, 1)).thenReturn(Optional.empty());
        when(repository.save(any(Antiguedad.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.calculate(100L, 2026, 1);

        ArgumentCaptor<Antiguedad> captor = ArgumentCaptor.forClass(Antiguedad.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getMesesEtec()).isZero();
    }

    @Test
    void indiceUsaPorcentajeYAniosTopeados() {
        Antiguedad antiguedad = Antiguedad.builder().legajoId(100L).anho(2026).mes(11)
                .mesesDocentes(120).mesesAdministrativos(480).build();
        when(repository.findByLegajoIdAndAnhoAndMes(100L, 2026, 11)).thenReturn(Optional.of(antiguedad));
        when(antiguedadLimiteRepository.findByMeses(120)).thenReturn(Optional.of(
                AntiguedadLimite.builder().desde(100).hasta(130).porcentaje(20).build()));

        assertThat(service.indiceAntiguedad(100L, 2026, 11)).containsExactly(new java.math.BigDecimal("0.20"), new java.math.BigDecimal("30"));
    }

    @Test
    void porLegajoVacioSiNoExisteAntiguedad() {
        when(repository.findByLegajoIdAndAnhoAndMes(100L, 2026, 11)).thenReturn(Optional.empty());
        AntiguedadView view = service.porLegajo(100L, 2026, 11);
        assertThat(view).isEqualTo(new AntiguedadView(null, null, null, null, null));
    }
}
