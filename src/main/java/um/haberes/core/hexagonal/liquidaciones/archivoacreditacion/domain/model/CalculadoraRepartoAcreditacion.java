package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Reglas de reparto del importe del item 99 entre las filas de CBU de un legajo.
 * Es lógica pura: no modifica las entidades recibidas.
 */
public final class CalculadoraRepartoAcreditacion {

    private static final BigDecimal CIEN = new BigDecimal(100);
    private static final byte RESTO_SI = (byte) 1;

    private CalculadoraRepartoAcreditacion() {
    }

    public static List<FilaAcreditacion> calcular(List<FilaAcreditacion> filas, BigDecimal importeTotal) {
        BigDecimal total = importeTotal == null ? BigDecimal.ZERO : importeTotal;
        BigDecimal resto = total;
        List<FilaAcreditacion> resultado = new ArrayList<>();
        if (filas == null) {
            return resultado;
        }
        for (FilaAcreditacion fila : filas) {
            BigDecimal acreditado = BigDecimal.ZERO;
            if (positivo(fila.getFijo())) {
                acreditado = fila.getFijo().min(resto);
                resto = resto.subtract(acreditado);
            }
            if (positivo(fila.getPorcentaje())) {
                acreditado = total.multiply(fila.getPorcentaje())
                        .divide(CIEN, 2, RoundingMode.HALF_UP);
                resto = resto.subtract(acreditado);
            }
            resultado.add(copia(fila, acreditado));
        }
        if (positivo(resto)) {
            for (FilaAcreditacion fila : resultado) {
                if (Byte.valueOf(RESTO_SI).equals(fila.getResto())) {
                    fila.setAcreditado(resto);
                    break;
                }
            }
        }
        return resultado;
    }

    private static FilaAcreditacion copia(FilaAcreditacion fila, BigDecimal acreditado) {
        return FilaAcreditacion.builder()
                .legajoBancoId(fila.getLegajoBancoId())
                .legajoId(fila.getLegajoId())
                .cbu(fila.getCbu())
                .fijo(fila.getFijo())
                .porcentaje(fila.getPorcentaje())
                .resto(fila.getResto())
                .acreditado(acreditado)
                .apellidoNombre(fila.getApellidoNombre())
                .cuil(fila.getCuil())
                .build();
    }

    private static boolean positivo(BigDecimal valor) {
        return valor != null && valor.compareTo(BigDecimal.ZERO) > 0;
    }
}
