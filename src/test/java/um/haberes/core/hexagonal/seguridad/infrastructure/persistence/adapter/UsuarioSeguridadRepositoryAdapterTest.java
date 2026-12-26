package um.haberes.core.hexagonal.seguridad.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.seguridad.domain.model.UsuarioSeguridad;
import um.haberes.core.hexagonal.seguridad.infrastructure.persistence.entity.UsuarioEntity;
import um.haberes.core.hexagonal.seguridad.infrastructure.persistence.repository.JpaUsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioSeguridadRepositoryAdapterTest {

    @Mock
    private JpaUsuarioRepository jpaUsuarioRepository;

    @InjectMocks
    private UsuarioSeguridadRepositoryAdapter adapter;

    @Test
    void traduceElFlagAdministradorDeLaEntidad() {
        when(jpaUsuarioRepository.findByLegajoId(725L)).thenReturn(Optional.of(
                UsuarioEntity.builder().legajoId(725L).administrador((byte) 1).build()));

        assertThat(adapter.findByLegajoId(725L))
                .contains(new UsuarioSeguridad(725L, true));
    }

    @Test
    void usuarioInexistenteDevuelveVacio() {
        when(jpaUsuarioRepository.findByLegajoId(99L)).thenReturn(Optional.empty());

        assertThat(adapter.findByLegajoId(99L)).isEmpty();
    }
}
