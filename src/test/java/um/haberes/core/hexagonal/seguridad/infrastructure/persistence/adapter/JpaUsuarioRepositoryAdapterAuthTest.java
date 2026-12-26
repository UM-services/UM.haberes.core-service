package um.haberes.core.hexagonal.seguridad.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.apache.commons.codec.digest.DigestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.seguridad.domain.model.UsuarioAuthView;
import um.haberes.core.hexagonal.seguridad.infrastructure.persistence.entity.UsuarioEntity;
import um.haberes.core.hexagonal.seguridad.infrastructure.persistence.repository.JpaUsuarioRepository;

@ExtendWith(MockitoExtension.class)
class JpaUsuarioRepositoryAdapterAuthTest {

    @Mock
    private JpaUsuarioRepository repository;

    @InjectMocks
    private JpaUsuarioRepositoryAdapter adapter;

    @Test
    void porLegajoIdMapeaFlagsDeAcceso() {
        when(repository.findByLegajoId(1001L)).thenReturn(Optional.of(UsuarioEntity.builder()
                .legajoId(1001L).usuarioId(5L).administrador((byte) 1).password("clave").build()));

        Optional<UsuarioAuthView> result = adapter.porLegajoId(1001L);

        assertThat(result).contains(new UsuarioAuthView(5L, 1001L, true, false));
    }

    @Test
    void porLegajoIdInexistenteDevuelveVacio() {
        when(repository.findByLegajoId(99L)).thenReturn(Optional.empty());

        assertThat(adapter.porLegajoId(99L)).isEmpty();
    }

    @Test
    void passwordValidaComparaElHashSha256() {
        UsuarioEntity stored = UsuarioEntity.builder().legajoId(1001L).password(DigestUtils.sha256Hex("clave")).build();
        when(repository.findByLegajoIdAndPassword(1001L, DigestUtils.sha256Hex("clave")))
                .thenReturn(Optional.of(stored));

        assertThat(adapter.passwordValida(1001L, "clave")).isTrue();
    }

    @Test
    void actualizarUltimoAccesoPersisteLastLogYBuild() {
        UsuarioEntity stored = UsuarioEntity.builder().legajoId(1001L).password("hash").build();
        when(repository.findByLegajoId(1001L)).thenReturn(Optional.of(stored));
        when(repository.save(any(UsuarioEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        adapter.actualizarUltimoAcceso(1001L, 42L);

        ArgumentCaptor<UsuarioEntity> captor = ArgumentCaptor.forClass(UsuarioEntity.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getBuild()).isEqualTo(42L);
        assertThat(captor.getValue().getLastLog()).isNotNull();
    }
}
