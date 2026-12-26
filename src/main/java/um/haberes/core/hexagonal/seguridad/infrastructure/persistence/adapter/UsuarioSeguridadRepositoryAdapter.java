package um.haberes.core.hexagonal.seguridad.infrastructure.persistence.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.seguridad.domain.model.UsuarioSeguridad;
import um.haberes.core.hexagonal.seguridad.domain.ports.out.UsuarioSeguridadRepository;
import um.haberes.core.hexagonal.seguridad.infrastructure.persistence.repository.JpaUsuarioRepository;

@Component
@RequiredArgsConstructor
public class UsuarioSeguridadRepositoryAdapter implements UsuarioSeguridadRepository {
    private final JpaUsuarioRepository jpaUsuarioRepository;

    @Override
    public Optional<UsuarioSeguridad> findByLegajoId(Long legajoId) {
        return jpaUsuarioRepository.findByLegajoId(legajoId)
                .map(entity -> new UsuarioSeguridad(entity.getLegajoId(),
                        entity.getAdministrador() != null && entity.getAdministrador() == 1));
    }
}
