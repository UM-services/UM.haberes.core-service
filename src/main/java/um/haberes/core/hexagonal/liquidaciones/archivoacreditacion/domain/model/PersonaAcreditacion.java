package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;
import java.text.MessageFormat;

public record PersonaAcreditacion(Long legajoId, BigDecimal documento, String apellido,
                                  String nombre, String cuil, Integer dependenciaId, String salida) {

    public String apellidoNombre() {
        return MessageFormat.format("{0}, {1}", apellido, nombre);
    }

    public Long getLegajoId() {
        return legajoId;
    }

    public BigDecimal getDocumento() {
        return documento;
    }

    public String getApellido() {
        return apellido;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCuil() {
        return cuil;
    }

    public Integer getDependenciaId() {
        return dependenciaId;
    }

    public String getSalida() {
        return salida;
    }

    public String getApellidoNombre() {
        return apellidoNombre();
    }
}
