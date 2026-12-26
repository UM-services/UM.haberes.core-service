package um.haberes.core.hexagonal.etec.presentismo_horas.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.etec.presentismo_horas.application.exception.EtecPresentismoHorasConflictoException;
import um.haberes.core.hexagonal.etec.presentismo_horas.application.exception.EtecPresentismoHorasException;
import um.haberes.core.hexagonal.etec.presentismo_horas.application.service.EtecPresentismoHorasValidator;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.model.EtecPresentismoHoras;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.out.EtecHorasPresentismoGateway;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.out.EtecPeriodoAcreditacionGateway;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.out.EtecPresentismoHorasRepository;

@ExtendWith(MockitoExtension.class)
class CreateEtecPresentismoHorasUseCaseImplTest {

    @Mock
    private EtecPresentismoHorasRepository repository;

    @Mock
    private EtecHorasPresentismoGateway horasGateway;

    @Mock
    private EtecPeriodoAcreditacionGateway acreditacionGateway;

    private EtecPresentismoHorasValidator validator;

    private CreateEtecPresentismoHorasUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        validator = new EtecPresentismoHorasValidator(repository, horasGateway, acreditacionGateway);
        useCase = new CreateEtecPresentismoHorasUseCaseImpl(repository, validator);
    }

    private Map<Integer, BigDecimal> horasPorSede(String horas) {
        return Map.of(1, new BigDecimal(horas));
    }

    private EtecPresentismoHoras presentismo() {
        return EtecPresentismoHoras.builder()
                .legajoId(100L)
                .anho(2026)
                .mes(11)
                .motivo("  Ausencia injustificada  ")
                .build();
    }

    private void periodoAbierto() {
        when(acreditacionGateway.estaAcreditado(2026, 11)).thenReturn(false);
    }

    @Test
    void tieneCargosHorasCuandoHayCursosEtecConHoras() {
        when(horasGateway.horasPorSede(100L, 2026, 11)).thenReturn(horasPorSede("10.00"));

        assertThat(validator.tieneCargosHoras(100L, 2026, 11)).isTrue();
    }

    @Test
    void noTieneCargosHorasSinCursosEtecOConCeroHoras() {
        when(horasGateway.horasPorSede(100L, 2026, 11)).thenReturn(horasPorSede("0.00"));

        assertThat(validator.tieneCargosHoras(100L, 2026, 11)).isFalse();
    }

    @Test
    void creaLaPerdidaPorHorasConMotivoNormalizado() {
        when(horasGateway.horasPorSede(100L, 2026, 11)).thenReturn(horasPorSede("10.00"));
        periodoAbierto();
        when(repository.existsByLegajoIdAndPeriodo(100L, 2026, 11)).thenReturn(false);
        when(repository.save(any(EtecPresentismoHoras.class))).thenAnswer(invocation -> {
            EtecPresentismoHoras item = invocation.getArgument(0);
            item.setPresentismoHorasId(7L);
            return item;
        });

        EtecPresentismoHoras created = useCase.createEtecPresentismoHoras(presentismo());

        assertThat(created.getPresentismoHorasId()).isEqualTo(7L);
        assertThat(created.getMotivo()).isEqualTo("Ausencia injustificada");
    }

    @Test
    void rechazaUnLegajoSinCursosEtec() {
        when(horasGateway.horasPorSede(100L, 2026, 11)).thenReturn(Map.of());
        periodoAbierto();

        assertThatThrownBy(() -> useCase.createEtecPresentismoHoras(presentismo()))
                .isInstanceOf(EtecPresentismoHorasException.class)
                .hasMessageContaining("no tiene cargos ETEC por horas");
    }

    @Test
    void rechazaUnPeriodoAcreditado() {
        when(acreditacionGateway.estaAcreditado(2026, 11)).thenReturn(true);

        assertThatThrownBy(() -> useCase.createEtecPresentismoHoras(presentismo()))
                .isInstanceOf(EtecPresentismoHorasConflictoException.class)
                .hasMessageContaining("acreditado");
    }

    @Test
    void rechazaUnaPerdidaYaRegistrada() {
        when(horasGateway.horasPorSede(100L, 2026, 11)).thenReturn(horasPorSede("10.00"));
        periodoAbierto();
        when(repository.existsByLegajoIdAndPeriodo(100L, 2026, 11)).thenReturn(true);

        assertThatThrownBy(() -> useCase.createEtecPresentismoHoras(presentismo()))
                .isInstanceOf(EtecPresentismoHorasConflictoException.class)
                .hasMessageContaining("ya tiene registrada");
    }

    @Test
    void envuelveElErrorDeLecturaDeHorasEtec() {
        when(horasGateway.horasPorSede(100L, 2026, 11))
                .thenThrow(new RuntimeException("sin geográfica"));

        assertThatThrownBy(() -> validator.tieneCargosHoras(100L, 2026, 11))
                .isInstanceOf(EtecPresentismoHorasException.class)
                .hasMessageContaining("No se pudieron leer las horas ETEC del legajo")
                .hasMessageContaining("sin geográfica");
    }

    @Test
    void rechazaUnMotivoVacio() {
        EtecPresentismoHoras item = presentismo();
        item.setMotivo("   ");

        assertThatThrownBy(() -> useCase.createEtecPresentismoHoras(item))
                .isInstanceOf(EtecPresentismoHorasException.class)
                .hasMessageContaining("motivo es obligatorio");
    }
}
