package um.haberes.core.hexagonal.liquidaciones.afip.domain.model;

import java.text.MessageFormat;

public record PersonaFiscalItemView(Long legajoId, String cuil, String apellido, String nombre,
                                     int estado, int estadoAfip, int situacionAfip,
                                     Integer actividadAfip, Integer localidadAfip,
                                     Integer modeloContratacionAfip, Long obraSocial) {
    public String apellidoNombre() {
        return MessageFormat.format("{0}, {1}", apellido, nombre);
    }
}
