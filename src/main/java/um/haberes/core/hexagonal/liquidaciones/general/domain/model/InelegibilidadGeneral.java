package um.haberes.core.hexagonal.liquidaciones.general.domain.model;

public record InelegibilidadGeneral(MotivoInelegibilidadGeneral motivo, String mensaje) {

    public static InelegibilidadGeneral de(MotivoInelegibilidadGeneral motivo, String mensaje) {
        return new InelegibilidadGeneral(motivo, mensaje);
    }
}
