package um.haberes.core.hexagonal.liquidaciones.individual.domain.model;

public record InelegibilidadIndividual(MotivoInelegibilidadIndividual motivo, String mensaje) {

    public static InelegibilidadIndividual de(MotivoInelegibilidadIndividual motivo, String mensaje) {
        return new InelegibilidadIndividual(motivo, mensaje);
    }
}
