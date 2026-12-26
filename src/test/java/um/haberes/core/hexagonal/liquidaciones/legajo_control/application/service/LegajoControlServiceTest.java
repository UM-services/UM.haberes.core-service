package um.haberes.core.hexagonal.liquidaciones.legajo_control.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControlView;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.PersonaLegajoControl;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.out.LegajoControlRepository;

@ExtendWith(MockitoExtension.class)
class LegajoControlServiceTest {
    @Mock private LegajoControlRepository repository;
    @InjectMocks private LegajoControlService service;

    @Test
    void porPeriodoProyectaVista() {
        LegajoControl lc = LegajoControl.builder().legajoControlId(1L).legajoId(10L).anho(2026).mes(11)
                .liquidado((byte) 1).fusionado((byte) 0).bonoEnviado((byte) 1).build();
        when(repository.findAllByPeriodo(2026, 11)).thenReturn(List.of(lc));
        assertThat(service.porPeriodo(2026, 11)).containsExactly(
                new LegajoControlView(1L, 10L, 2026, 11, (byte) 1, (byte) 0, (byte) 1));
    }

    @Test
    void desmarcarPeriodoPoneLiquidadoEnCero() {
        LegajoControl lc = LegajoControl.builder().legajoControlId(1L).legajoId(10L).liquidado((byte) 1).build();
        when(repository.findAllByPeriodo(2026, 11)).thenReturn(List.of(lc));
        service.desmarcarPeriodo(2026, 11);
        assertThat(lc.getLiquidado()).isEqualTo((byte) 0);
        verify(repository).saveAll(anyList());
    }

    @Test
    void liquidadosSijpMapeaPersonaFiscal() {
        PersonaLegajoControl p = PersonaLegajoControl.builder().legajoId(10L).cuil("20-1").apellido("A")
                .nombre("B").estado(1).estadoAfip(1).situacionAfip(1).build();
        LegajoControl lc = LegajoControl.builder().legajoId(10L).persona(p).build();
        when(repository.findAllLiquidadoByPeriodo(2026, 11)).thenReturn(List.of(lc));
        List<LegajoControlSijpView> views = service.liquidadosSijp(2026, 11);
        assertThat(views).hasSize(1);
        assertThat(views.get(0).legajoId()).isEqualTo(10L);
        assertThat(views.get(0).persona().cuil()).isEqualTo("20-1");
    }
}
