package um.haberes.core.hexagonal.etec.presentismo.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.etec.presentismo.application.exception.EtecPresentismoConflictoException;
import um.haberes.core.hexagonal.etec.presentismo.application.exception.EtecPresentismoException;
import um.haberes.core.hexagonal.etec.presentismo.application.service.EtecPresentismoValidator;
import um.haberes.core.hexagonal.etec.presentismo.domain.model.EtecAsignacionCargoPresentismo;
import um.haberes.core.hexagonal.etec.presentismo.domain.model.EtecPresentismo;
import um.haberes.core.hexagonal.etec.presentismo.domain.ports.out.EtecAsignacionCargoPresentismoGateway;
import um.haberes.core.hexagonal.etec.presentismo.domain.ports.out.EtecPeriodoAcreditacionGateway;
import um.haberes.core.hexagonal.etec.presentismo.domain.ports.out.EtecPresentismoRepository;

@ExtendWith(MockitoExtension.class)
class CreateEtecPresentismoUseCaseImplTest {

    @Mock
    private EtecPresentismoRepository repository;

    @Mock
    private EtecAsignacionCargoPresentismoGateway asignacionGateway;

    @Mock
    private EtecPeriodoAcreditacionGateway acreditacionGateway;

    private EtecPresentismoValidator validator;

    private CreateEtecPresentismoUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        validator = new EtecPresentismoValidator(repository, asignacionGateway, acreditacionGateway);
        useCase = new CreateEtecPresentismoUseCaseImpl(repository, validator);
    }

    private EtecAsignacionCargoPresentismo asignacion() {
        return EtecAsignacionCargoPresentismo.builder()
                .asignacionCargoId(12L)
                .legajoId(100L)
                .categoriaId(992)
                .dependenciaId(7)
                .build();
    }

    private EtecPresentismo presentismo() {
        return EtecPresentismo.builder()
                .asignacionCargoId(12L)
                .anho(2026)
                .mes(11)
                .motivo("  Ausencia injustificada  ")
                .build();
    }

    private void periodoAbierto() {
        when(acreditacionGateway.estaAcreditado(2026, 11)).thenReturn(false);
    }

    @Test
    void creaLaPerdidaDePresentismoConMotivoNormalizado() {
        when(asignacionGateway.findById(12L)).thenReturn(Optional.of(asignacion()));
        when(asignacionGateway.estaVigente(12L, 100L, 2026, 11)).thenReturn(true);
        periodoAbierto();
        when(repository.existsByAsignacionCargoIdAndPeriodo(12L, 2026, 11)).thenReturn(false);
        when(repository.save(any(EtecPresentismo.class))).thenAnswer(invocation -> {
            EtecPresentismo item = invocation.getArgument(0);
            item.setPresentismoId(5L);
            return item;
        });

        EtecPresentismo created = useCase.createEtecPresentismo(presentismo());

        assertThat(created.getPresentismoId()).isEqualTo(5L);
        assertThat(created.getMotivo()).isEqualTo("Ausencia injustificada");
    }

    @Test
    void rechazaUnPeriodoAcreditado() {
        when(acreditacionGateway.estaAcreditado(2026, 11)).thenReturn(true);

        assertThatThrownBy(() -> useCase.createEtecPresentismo(presentismo()))
                .isInstanceOf(EtecPresentismoConflictoException.class)
                .hasMessageContaining("acreditado");
    }

    @Test
    void rechazaUnaAsignacionQueNoEstaVigenteEnElPeriodo() {
        when(asignacionGateway.findById(12L)).thenReturn(Optional.of(asignacion()));
        when(asignacionGateway.estaVigente(12L, 100L, 2026, 11)).thenReturn(false);
        periodoAbierto();

        assertThatThrownBy(() -> useCase.createEtecPresentismo(presentismo()))
                .isInstanceOf(EtecPresentismoException.class)
                .hasMessageContaining("no está vigente");
    }

    @Test
    void rechazaUnaPerdidaYaRegistradaParaLaMismaAsignacionYPeriodo() {
        when(asignacionGateway.findById(12L)).thenReturn(Optional.of(asignacion()));
        when(asignacionGateway.estaVigente(12L, 100L, 2026, 11)).thenReturn(true);
        periodoAbierto();
        when(repository.existsByAsignacionCargoIdAndPeriodo(12L, 2026, 11)).thenReturn(true);

        assertThatThrownBy(() -> useCase.createEtecPresentismo(presentismo()))
                .isInstanceOf(EtecPresentismoConflictoException.class)
                .hasMessageContaining("ya tiene registrada");
    }

    @Test
    void rechazaUnMotivoVacio() {
        EtecPresentismo item = presentismo();
        item.setMotivo("   ");

        assertThatThrownBy(() -> useCase.createEtecPresentismo(item))
                .isInstanceOf(EtecPresentismoException.class)
                .hasMessageContaining("motivo es obligatorio");
    }
}
