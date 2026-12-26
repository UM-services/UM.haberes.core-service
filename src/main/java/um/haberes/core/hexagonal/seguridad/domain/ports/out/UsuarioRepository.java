package um.haberes.core.hexagonal.seguridad.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.seguridad.domain.model.Usuario;

public interface UsuarioRepository {
    List<Usuario> findAllByOrderByLegajoIdAsc();
    Optional<Usuario> findByLegajoId(Long legajoId);
    Optional<Usuario> findByLegajoIdAndPassword(Long legajoId, String password);
    Usuario save(Usuario usuario);
    long countByAdministrador(Byte administrador);
}
