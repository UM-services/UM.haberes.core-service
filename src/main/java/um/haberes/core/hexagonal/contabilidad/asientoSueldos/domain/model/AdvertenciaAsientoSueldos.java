package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;

/** Aviso no bloqueante de la propuesta del asiento. */
public record AdvertenciaAsientoSueldos(
        String codigo,
        String mensaje,
        BigDecimal numeroCuenta) {

    public static AdvertenciaAsientoSueldos de(String codigo, String mensaje) {
        return new AdvertenciaAsientoSueldos(codigo, mensaje, null);
    }

    public static AdvertenciaAsientoSueldos de(String codigo, String mensaje, BigDecimal numeroCuenta) {
        return new AdvertenciaAsientoSueldos(codigo, mensaje, numeroCuenta);
    }
}
