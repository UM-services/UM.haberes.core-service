package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Reglas de validación de un legajo/CBU para la acreditación bancaria. */
public final class ValidadorAcreditacion {

    public static final String MOTIVO_EXCLUIDO = "Excluido";
    public static final String MOTIVO_CBU = "Error de CBU";
    public static final String MOTIVO_IMPORTE = "Sin importe a PAGAR";
    public static final String MOTIVO_CUIL = "Error de CUIL";
    public static final String MOTIVO_SANTANDER = "No corresponde SANTANDER";
    public static final String MOTIVO_OTROS = "No Corresponde OTROS BANCOS";
    public static final String MOTIVO_SIN_LIQUIDACION = "Sin liquidación";
    public static final String MOTIVO_SIN_PERSONA = "Sin persona";
    public static final String MOTIVO_SIN_CBU = "Sin CBU";

    public static final String PREFIJO_CBU_SANTANDER = "072";

    private ValidadorAcreditacion() {
    }

    public static List<String> motivos(Long legajoId, String cbu, BigDecimal importe, String cuil,
            boolean personaPresente, boolean liquidacionPresente, Set<Long> excluidos,
            BancoArchivoAcreditacion banco, String motivoForzado) {
        List<String> motivos = new ArrayList<>();
        if (motivoForzado != null) {
            motivos.add(motivoForzado);
            return motivos;
        }
        if (excluidos != null && excluidos.contains(legajoId)) {
            motivos.add(MOTIVO_EXCLUIDO);
            return motivos;
        }
        if (!personaPresente) {
            motivos.add(MOTIVO_SIN_PERSONA);
            return motivos;
        }
        String cbuValor = cbu == null ? "" : cbu;
        if (banco == BancoArchivoAcreditacion.SANTANDER
                && !cbuValor.startsWith(PREFIJO_CBU_SANTANDER)) {
            motivos.add(MOTIVO_SANTANDER);
            return motivos;
        }
        if (banco == BancoArchivoAcreditacion.OTROS_BANCOS
                && cbuValor.startsWith(PREFIJO_CBU_SANTANDER)) {
            motivos.add(MOTIVO_OTROS);
            return motivos;
        }
        boolean cbuOk = cbuValor.length() == 22;
        BigDecimal valor = importe == null ? BigDecimal.ZERO : importe;
        boolean importeOk = valor.compareTo(BigDecimal.ZERO) > 0;
        if (banco == BancoArchivoAcreditacion.SANTANDER) {
            if (!cbuOk) {
                motivos.add(MOTIVO_CBU);
            }
            if (!importeOk) {
                motivos.add(MOTIVO_IMPORTE);
            }
        } else if (!importeOk) {
            motivos.add(MOTIVO_IMPORTE);
        } else if (!cbuOk) {
            motivos.add(MOTIVO_CBU);
        }
        if (importeOk && !cuilValido(cuil)) {
            motivos.add(MOTIVO_CUIL);
        }
        if (motivos.isEmpty() && !liquidacionPresente) {
            motivos.add(MOTIVO_SIN_LIQUIDACION);
        }
        return motivos;
    }

    public static boolean cuilValido(String cuil) {
        return cuil != null && cuil.matches("\\d{11}");
    }
}
