package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.out.CodigoGrupoRepository;

@ExtendWith(MockitoExtension.class)
class CodigoGrupoServiceVersionTest {

    @Mock
    private CodigoGrupoRepository repository;

    @InjectMocks
    private CodigoGrupoService service;

    @Test
    void versionCombinaCantidadUltimoUpdatedYUltimoId() {
        CodigoGrupo entity = new CodigoGrupo();
        entity.setCodigoId(989);
        entity.setUpdated(LocalDateTime.of(2026, 11, 24, 5, 51, 57));

        when(repository.count()).thenReturn(117L);
        when(repository.findTopByOrderByUpdatedDesc()).thenReturn(Optional.of(entity));
        when(repository.findTopByOrderByCodigoIdDesc()).thenReturn(Optional.of(entity));

        assertThat(service.version()).isEqualTo("117|2026-11-24T05:51:57|989");
    }

    @Test
    void versionFuncionaConCatalogoVacio() {
        when(repository.count()).thenReturn(0L);
        when(repository.findTopByOrderByUpdatedDesc()).thenReturn(Optional.empty());
        when(repository.findTopByOrderByCodigoIdDesc()).thenReturn(Optional.empty());

        assertThat(service.version()).isEqualTo("0||");
    }
}
