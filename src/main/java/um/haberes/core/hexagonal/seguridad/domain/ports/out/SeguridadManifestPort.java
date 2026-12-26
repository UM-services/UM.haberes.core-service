package um.haberes.core.hexagonal.seguridad.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.seguridad.domain.model.PermisoSemilla;
import um.haberes.core.hexagonal.seguridad.domain.model.RolSemilla;

/** Carga de manifiestos YAML de permisos y roles. */
public interface SeguridadManifestPort {

    List<PermisoSemilla> loadPermisos();

    List<RolSemilla> loadRoles();
}
