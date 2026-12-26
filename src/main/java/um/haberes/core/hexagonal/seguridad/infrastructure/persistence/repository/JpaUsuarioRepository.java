package um.haberes.core.hexagonal.seguridad.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.seguridad.infrastructure.persistence.entity.UsuarioEntity;

public interface JpaUsuarioRepository extends JpaRepository<UsuarioEntity, Long> {
    Optional<UsuarioEntity> findByLegajoId(Long legajoId);
    Optional<UsuarioEntity> findByLegajoIdAndPassword(Long legajoId, String password);
    List<UsuarioEntity> findAllByOrderByLegajoIdAsc();
    long countByAdministrador(Byte administrador);
}
