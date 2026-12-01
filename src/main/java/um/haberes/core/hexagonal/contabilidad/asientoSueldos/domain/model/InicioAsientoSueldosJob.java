package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

/** Resultado de pedir la creación de un job de generación individual. */
public record InicioAsientoSueldosJob(boolean iniciado, String motivo, AsientoSueldosJob job) {

    public static InicioAsientoSueldosJob iniciado(AsientoSueldosJob job) {
        return new InicioAsientoSueldosJob(true, null, job);
    }

    public static InicioAsientoSueldosJob noIniciado(String motivo, AsientoSueldosJob job) {
        return new InicioAsientoSueldosJob(false, motivo, job);
    }
}
