package um.haberes.core.hexagonal.liquidaciones.actividad.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.actividad.application.service.ActividadService;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.ActividadPeriodoView;

@ExtendWith(MockitoExtension.class)
class GetActividadByPeriodoUseCaseImplTest {

    @Mock
    private ActividadService service;

    @InjectMocks
    private GetActividadByPeriodoUseCaseImpl useCase;

    @Test
    void porPeriodoConservaLegajoYFlagDocente() {
        Actividad docente = new Actividad();
        docente.setLegajoId(100L);
        docente.setDocente((byte) 1);
        Actividad noDocente = new Actividad();
        noDocente.setLegajoId(200L);
        noDocente.setDocente((byte) 0);
        when(service.findAllByAnhoAndMes(2026, 11)).thenReturn(List.of(docente, noDocente));

        List<ActividadPeriodoView> result = useCase.porPeriodo(2026, 11);

        assertThat(result).containsExactly(
                new ActividadPeriodoView(100L, (byte) 1),
                new ActividadPeriodoView(200L, (byte) 0));
    }
}
