package um.haberes.core.hexagonal.seguridad.domain.ports.out;

/** Configuración de seguridad consumida por los servicios de aplicación. */
public interface SeguridadConfigPort {

    boolean isManifestDryRun();
}
