package um.haberes.core.hexagonal.seguridad.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.seguridad.application.exception.UsuarioException;
import um.haberes.core.hexagonal.seguridad.domain.model.Usuario;
import um.haberes.core.hexagonal.seguridad.domain.model.UsuarioAuthView;
import um.haberes.core.hexagonal.seguridad.domain.ports.out.UsuarioAuthGateway;
import um.haberes.core.hexagonal.seguridad.domain.ports.out.UsuarioRepository;
import um.haberes.core.hexagonal.seguridad.infrastructure.persistence.entity.UsuarioEntity;
import um.haberes.core.hexagonal.seguridad.infrastructure.persistence.repository.JpaUsuarioRepository;
import um.haberes.core.util.Tool;

@Component
@RequiredArgsConstructor
public class JpaUsuarioRepositoryAdapter implements UsuarioRepository, UsuarioAuthGateway {
    private final JpaUsuarioRepository repository;

    @Override
    public List<Usuario> findAllByOrderByLegajoIdAsc() {
        return repository.findAllByOrderByLegajoIdAsc().stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Usuario> findByLegajoId(Long legajoId) {
        return repository.findByLegajoId(legajoId).map(this::toDomain);
    }

    @Override
    public Optional<Usuario> findByLegajoIdAndPassword(Long legajoId, String password) {
        return repository.findByLegajoIdAndPassword(legajoId, password).map(this::toDomain);
    }

    @Override
    public Usuario save(Usuario usuario) {
        UsuarioEntity entity = repository.findByLegajoId(usuario.getLegajoId()).orElseGet(UsuarioEntity::new);
        entity.setLegajoId(usuario.getLegajoId());
        entity.setPassword(usuario.getPassword());
        entity.setLastLog(usuario.getLastLog());
        entity.setBuild(usuario.getBuild());
        entity.setUsuarioId(usuario.getUsuarioId());
        entity.setFacultadId(usuario.getFacultadId());
        entity.setAdministrador(usuario.getAdministrador());
        return toDomain(repository.save(entity));
    }

    @Override
    public long countByAdministrador(Byte administrador) {
        return repository.countByAdministrador(administrador);
    }

    @Override
    public Optional<UsuarioAuthView> porLegajoId(Long legajoId) {
        return repository.findByLegajoId(legajoId).map(usuario -> {
            boolean administrador = usuario.getAdministrador() != null && usuario.getAdministrador() == 1;
            boolean primerIngreso = usuario.getPassword() == null || usuario.getPassword().isBlank();
            return new UsuarioAuthView(usuario.getUsuarioId(), usuario.getLegajoId(), administrador, primerIngreso);
        });
    }

    @Override
    public boolean passwordValida(Long legajoId, String password) {
        return repository.findByLegajoIdAndPassword(legajoId, DigestUtils.sha256Hex(password)).isPresent();
    }

    @Override
    public void actualizarUltimoAcceso(Long legajoId, Long build) {
        Usuario usuario = repository.findByLegajoId(legajoId).map(this::toDomain)
                .orElseThrow(() -> new UsuarioException(legajoId));
        save(usuario.toBuilder().lastLog(Tool.hourAbsoluteArgentina()).build(build).build());
    }

    private Usuario toDomain(UsuarioEntity e) {
        if (e == null) return null;
        return Usuario.builder().legajoId(e.getLegajoId()).password(e.getPassword()).lastLog(e.getLastLog())
                .build(e.getBuild()).usuarioId(e.getUsuarioId()).facultadId(e.getFacultadId())
                .administrador(e.getAdministrador()).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
