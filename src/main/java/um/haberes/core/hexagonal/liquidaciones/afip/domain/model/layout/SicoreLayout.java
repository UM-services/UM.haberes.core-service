package um.haberes.core.hexagonal.liquidaciones.afip.domain.model.layout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.RegistroRetencion;

/**
 * Layout del archivo SICORE.
 *
 * <p>
 * Contrato heredado de {@code bonos.vb6/clsTXTRetencion.cls}: cada registro tiene exactamente
 * <b>211</b> caracteres (con CUIL de 11 dígitos), sin separadores, importes con coma decimal y
 * relleno de espacios, encoding ANSI (windows-1252) y fin de línea CRLF. El orden y los anchos
 * no se modifican: es el contrato de presentación ante AFIP.
 * </p>
 */
public final class SicoreLayout {

    public static final int LONGITUD_LINEA = 211;

    public static final String FIN_LINEA = "\r\n";

    public static final Charset CHARSET_ANSI = Charset.forName("windows-1252");

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String RESTO = "                              0                      0000";

    private SicoreLayout() {
    }

    public static String render(RegistroRetencion registro, int secuencia) {
        StringBuilder linea = new StringBuilder(LONGITUD_LINEA);
        linea.append(numero(registro.getComprobante(), 2));
        linea.append(fecha(registro.getFechaEmisionComp()));
        linea.append("000000000000").append("   ");
        linea.append("             0,00");
        linea.append(numero(787, 3));
        linea.append(numero(160, 3));
        linea.append(numero(1, 1));
        linea.append(importe(registro.getBaseCalculo(), 14));
        linea.append(fecha(registro.getFechaEmisionRet()));
        linea.append(numero(1, 2));
        linea.append(numero(0, 1));
        linea.append(importe(registro.getImporteRetencion(), 14));
        linea.append(importe(registro.getPorcentajeExclusion(), 6));
        linea.append("          ");
        linea.append(numero(86, 2));
        linea.append(registro.getNumeroDocumento() == null ? "" : registro.getNumeroDocumento());
        linea.append("         ");
        linea.append("00000000000000");
        linea.append(RESTO);
        linea.append(registro.getFechaEmisionComp() == null ? "    " : registro.getFechaEmisionComp().getYear());
        linea.append(numero(secuencia, 6));

        String resultado = linea.toString();
        if (resultado.length() != LONGITUD_LINEA) {
            throw new IllegalStateException(
                    "Registro SICORE con longitud " + resultado.length() + " (esperada " + LONGITUD_LINEA + ")");
        }
        return resultado;
    }

    private static String numero(long valor, int ancho) {
        return String.format("%0" + ancho + "d", valor);
    }

    private static String fecha(LocalDate valor) {
        return valor == null ? "          " : valor.format(FECHA);
    }

    /**
     * Importe de 2 decimales con coma decimal, alineado a la derecha (equivalente a
     * {@code Right(Space(n) & Replace(Format(v, "0.00"), ".", ","), n)}).
     */
    private static String importe(BigDecimal valor, int ancho) {
        BigDecimal importe = valor == null ? BigDecimal.ZERO : valor;
        String texto = importe.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
        if (texto.length() > ancho) {
            return texto.substring(texto.length() - ancho);
        }
        return " ".repeat(ancho - texto.length()) + texto;
    }
}
