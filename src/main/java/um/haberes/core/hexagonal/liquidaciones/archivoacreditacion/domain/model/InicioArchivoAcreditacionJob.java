package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

/** Resultado de pedir la creación de un job. */
public record InicioArchivoAcreditacionJob(boolean iniciado, String motivo, ArchivoAcreditacionJob job) {

    public static InicioArchivoAcreditacionJob iniciado(ArchivoAcreditacionJob job) {
        return new InicioArchivoAcreditacionJob(true, null, job);
    }

    public static InicioArchivoAcreditacionJob noIniciado(String motivo, ArchivoAcreditacionJob job) {
        return new InicioArchivoAcreditacionJob(false, motivo, job);
    }
}
