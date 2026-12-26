package um.haberes.core.hexagonal.seguridad.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.seguridad.domain.model.UsuarioAuthView;

public interface UsuarioAuthGateway {

    Optional<UsuarioAuthView> porLegajoId(Long legajoId);

    boolean passwordValida(Long legajoId, String password);

    void actualizarUltimoAcceso(Long legajoId, Long build);
}
