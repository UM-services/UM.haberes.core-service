package um.haberes.core.hexagonal.liquidaciones.afip.domain.model.layout;

import java.nio.charset.Charset;

import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.RegistroRegistral;

/**
 * Layout del archivo Registral (docente y no docente).
 *
 * <p>
 * Contrato heredado de {@code bonos.vb6/clsTXTRegistral.cls}: cada registro tiene exactamente
 * <b>129</b> caracteres, sin separadores, con los campos no usados en espacios, encoding ANSI
 * (windows-1252) y fin de línea CRLF. El orden y los anchos no se modifican.
 * </p>
 */
public final class RegistralLayout {

    public static final int LONGITUD_LINEA = 129;

    public static final String FIN_LINEA = "\r\n";

    public static final Charset CHARSET_ANSI = Charset.forName("windows-1252");

    private RegistralLayout() {
    }

    public static String render(RegistroRegistral registro) {
        StringBuilder linea = new StringBuilder(LONGITUD_LINEA);
        linea.append(numero(registro.getTipoRegistro(), 2));
        linea.append(texto(registro.getCodigoMovimiento(), 2));
        linea.append(ceros(registro.getCuil(), 11));
        linea.append(" ");
        linea.append("   ");
        linea.append("          ");
        linea.append("          ");
        linea.append("      ");
        linea.append(numero(registro.getCodigoSituacionRevista(), 2));
        linea.append("          ");
        linea.append("               ");
        linea.append(" ");
        linea.append("     ");
        linea.append("      ");
        linea.append("    ");
        linea.append(numero(registro.getRectificacion(), 2));
        linea.append(derecha(registro.getCodigoConvenioColectivoTrabajo(), 10));
        if (registro.getCategoriaProfesional() == 0L) {
            linea.append("      ");
        } else {
            linea.append(numero(registro.getCategoriaProfesional(), 6));
        }
        linea.append("   ");
        linea.append("          ");
        linea.append("          ");

        String resultado = linea.toString();
        if (resultado.length() != LONGITUD_LINEA) {
            throw new IllegalStateException(
                    "Registro Registral con longitud " + resultado.length() + " (esperada " + LONGITUD_LINEA + ")");
        }
        return resultado;
    }

    private static String numero(long valor, int ancho) {
        return String.format("%0" + ancho + "d", valor);
    }

    /** Texto alineado a la izquierda y rellenado con espacios hasta el ancho. */
    private static String texto(String valor, int ancho) {
        String texto = valor == null ? "" : valor;
        if (texto.length() >= ancho) {
            return texto.substring(0, ancho);
        }
        return texto + " ".repeat(ancho - texto.length());
    }

    /** CUIL numérico alineado a la izquierda con ceros. */
    private static String ceros(String valor, int ancho) {
        String texto = valor == null ? "" : valor;
        if (texto.length() >= ancho) {
            return texto.substring(texto.length() - ancho);
        }
        return "0".repeat(ancho - texto.length()) + texto;
    }

    /** Texto alineado a la derecha (equivalente a {@code Right(Space(n) & v, n)}). */
    private static String derecha(String valor, int ancho) {
        String texto = valor == null ? "" : valor;
        if (texto.length() >= ancho) {
            return texto.substring(texto.length() - ancho);
        }
        return " ".repeat(ancho - texto.length()) + texto;
    }
}
