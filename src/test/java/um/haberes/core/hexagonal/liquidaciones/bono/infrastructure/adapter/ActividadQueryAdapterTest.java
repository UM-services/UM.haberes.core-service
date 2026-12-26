package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.CreateActividadUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.GetActividadByUniqueUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.UpdateActividadUseCase;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.model.Actividad;

@ExtendWith(MockitoExtension.class)
class ActividadQueryAdapterTest {

    @Mock private GetActividadByUniqueUseCase getUseCase;
    @Mock private CreateActividadUseCase createUseCase;
    @Mock private UpdateActividadUseCase updateUseCase;
    @InjectMocks private ActividadQueryAdapter adapter;

    @Test
    void mapeaActividadExistenteYVaciaSiNoExiste() {
        var actividad = um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad.builder()
                .actividadId(1L).legajoId(100L).anho(2026).mes(11).docente((byte) 1).build();
        when(getUseCase.findOptional(100L, 2026, 11)).thenReturn(Optional.of(actividad));
        when(getUseCase.findOptional(101L, 2026, 11)).thenReturn(Optional.empty());

        var result = adapter.findByLegajoIdAndAnhoAndMes(100L, 2026, 11);
        assertThat(result).isPresent();
        assertThat(result.get().getActividadId()).isEqualTo(1L);
        assertThat(adapter.findByLegajoIdAndAnhoAndMes(101L, 2026, 11)).isEmpty();
    }

    @Test
    void creaYActualizaSegunId() {
        var sinId = Actividad.builder().legajoId(100L).anho(2026).mes(11).docente((byte) 1).build();
        var creada = um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad.builder()
                .actividadId(1L).legajoId(100L).anho(2026).mes(11).docente((byte) 1).build();
        when(createUseCase.add(100L, 2026, 11, (byte) 1, (byte) 0, (byte) 0, null)).thenReturn(creada);
        assertThat(adapter.save(sinId).getActividadId()).isEqualTo(1L);
        verify(createUseCase).add(100L, 2026, 11, (byte) 1, (byte) 0, (byte) 0, null);

        var conId = Actividad.builder().actividadId(1L).legajoId(100L).anho(2026).mes(11).docente((byte) 0).build();
        var actualizada = um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad.builder()
                .actividadId(1L).legajoId(100L).anho(2026).mes(11).docente((byte) 0).build();
        when(updateUseCase.updateValues(1L, (byte) 0, (byte) 0, (byte) 0, null)).thenReturn(Optional.of(actualizada));
        assertThat(adapter.save(conId).getActividadId()).isEqualTo(1L);
        verify(updateUseCase).updateValues(1L, (byte) 0, (byte) 0, (byte) 0, null);
    }
}
