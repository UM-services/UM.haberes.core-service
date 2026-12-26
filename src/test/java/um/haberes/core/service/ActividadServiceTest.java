package um.haberes.core.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.haberes.core.hexagonal.liquidaciones.actividad.application.service.ActividadService;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.out.ActividadPeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.out.ActividadRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActividadServiceTest {

    @Mock
    private ActividadRepository repository;

    @Mock
    private ActividadPeriodoRepository actividadPeriodoRepository;

    @InjectMocks
    private ActividadService actividadService;

    @Test
    void testFindAllByLegajoId() {
        Actividad actividad = new Actividad();
        actividad.setLegajoId(123L);
        actividad.setAnho(2025);
        actividad.setMes(7);

        when(repository.findAllByLegajoId(123L)).thenReturn(List.of(actividad));

        List<Actividad> result = actividadService.findAllByLegajoId(123L);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLegajoId()).isEqualTo(123L);
        verify(repository).findAllByLegajoId(123L);
    }

    @Test
    void testAdd() {
        Actividad actividadToSave = new Actividad();
        actividadToSave.setLegajoId(456L);

        Actividad savedActividad = new Actividad();
        savedActividad.setActividadId(1L);
        savedActividad.setLegajoId(456L);

        when(repository.save(any(Actividad.class))).thenReturn(savedActividad);

        Actividad result = actividadService.add(actividadToSave);

        assertThat(result).isNotNull();
        assertThat(result.getActividadId()).isEqualTo(1L);
        assertThat(result.getLegajoId()).isEqualTo(456L);
        verify(repository).save(any(Actividad.class));
    }

    @Test
    void testUpdate() {
        Long actividadId = 1L;
        Actividad existingActividad = new Actividad();
        existingActividad.setActividadId(actividadId);
        existingActividad.setDocente((byte) 0);

        Actividad newActividadData = new Actividad();
        newActividadData.setDocente((byte) 1);

        when(repository.findById(actividadId)).thenReturn(Optional.of(existingActividad));
        when(repository.save(any(Actividad.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Actividad result = actividadService.update(newActividadData, actividadId);

        assertThat(result).isNotNull();
        assertThat(result.getActividadId()).isEqualTo(actividadId);
        assertThat(result.getDocente()).isEqualTo((byte) 1);
        verify(repository).findById(actividadId);
        verify(repository).save(any(Actividad.class));
    }
}
