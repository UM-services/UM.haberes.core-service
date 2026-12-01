package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AdvertenciaAsientoSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPropuesta;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ContextoPropuestaSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ContextoPropuestaSueldos.AporteImputado;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ContextoPropuestaSueldos.SueldoImputado;

/**
 * Motor de propuesta del asiento de sueldos. Traducción literal de
 * {@code frmAsiento.cmdProponer_Click} (bonos.vb6, L1091–1582).
 *
 * <p>Paridad deliberada con el legacy, incluidos sus defectos conocidos:</p>
 * <ol>
 *   <li>los siete aranceles comunes usan el total del código 78 (leasing) como valor residual;</li>
 *   <li>el anticipo de sueldos ({@code 10202010001}) se propone en el Haber;</li>
 *   <li>una cuenta de aportes que colisiona con una de sueldos no agrega la línea, pero sí suma
 *       el porcentaje al total de contribuciones que se informa.</li>
 * </ol>
 *
 * <p>No depende de Spring ni de JPA: se prueba con un período dorado.</p>
 */
public final class PropuestaAsientoSueldosBuilder {

    public static final BigDecimal SUELDOS_A_PAGAR = new BigDecimal("20101010002");
    public static final BigDecimal LEYES_SOCIALES_A_PAGAR = new BigDecimal("20101010003");
    public static final BigDecimal PRESTAMOS_SA = new BigDecimal("20101010007");
    public static final BigDecimal EMBARGOS = new BigDecimal("20101010008");
    public static final BigDecimal GANANCIAS = new BigDecimal("20101010009");
    public static final BigDecimal DIFERENCIA_OSDE = new BigDecimal("20101010013");
    public static final BigDecimal RETENCIONES_SOEME = new BigDecimal("20101010016");
    public static final BigDecimal RETENCIONES_SADOP = new BigDecimal("20101010017");
    public static final BigDecimal ANTICIPO_SUELDOS = new BigDecimal("10202010001");
    public static final BigDecimal SEGURO_COLECTIVO = new BigDecimal("20101010019");
    public static final BigDecimal ECI = new BigDecimal("20101010020");
    public static final BigDecimal LEASING_FCJS = new BigDecimal("40104020003");

    static final List<BigDecimal> ARANCELES = List.of(
            new BigDecimal("30101010003"),
            new BigDecimal("30101020003"),
            new BigDecimal("30101030003"),
            new BigDecimal("30101040003"),
            new BigDecimal("30101070003"),
            new BigDecimal("30101080003"),
            new BigDecimal("30101090003"));

    /** Cuenta fija de Haber y cómo se obtiene su importe. */
    private static final List<CuentaFija> CUENTAS_FIJAS = List.of(
            new CuentaFija(PRESTAMOS_SA, 84, false, true),
            new CuentaFija(EMBARGOS, 77, false, true),
            new CuentaFija(EMBARGOS, 79, false, false),
            new CuentaFija(GANANCIAS, 81, false, true),
            new CuentaFija(GANANCIAS, 88, true, false),
            new CuentaFija(DIFERENCIA_OSDE, 87, false, true),
            new CuentaFija(RETENCIONES_SOEME, 86, false, true),
            new CuentaFija(RETENCIONES_SADOP, 80, false, true),
            new CuentaFija(ANTICIPO_SUELDOS, 76, false, true),
            new CuentaFija(SEGURO_COLECTIVO, 89, false, true),
            new CuentaFija(ECI, 65, false, true),
            new CuentaFija(LEASING_FCJS, 78, false, true));

    private static final BigDecimal CIEN = new BigDecimal("100");

    private PropuestaAsientoSueldosBuilder() {
    }

    public static AsientoSueldosPropuesta construir(ContextoPropuestaSueldos contexto) {
        List<AdvertenciaAsientoSueldos> advertencias = new ArrayList<>();
        List<AsientoSueldosLinea> lineas = new ArrayList<>();
        Set<BigDecimal> presentes = new HashSet<>();

        String concepto = concepto(contexto);
        BigDecimal totalSueldos = BigDecimal.ZERO;
        BigDecimal totalContribuciones = BigDecimal.ZERO;

        // 1. Sueldos del bruto (Debe, ajustables)
        for (SueldoImputado sueldo : contexto.sueldos()) {
            if (esCero(sueldo.importe())) {
                continue;
            }
            BigDecimal importe = escalar(sueldo.importe());
            lineas.add(new AsientoSueldosLinea(sueldo.cuenta(), nombre(contexto, sueldo.cuenta()), (byte) 1,
                    importe, concepto, true, importe));
            presentes.add(sueldo.cuenta());
            totalSueldos = totalSueldos.add(importe);
        }

        // 2. Aportes del bruto (Debe, distribuidos por porcentaje imputado)
        BigDecimal baseAportes = nvl(contexto.totalAportes());
        for (AporteImputado aporte : contexto.aportes()) {
            BigDecimal importe = baseAportes.multiply(nvl(aporte.porcentaje()))
                    .setScale(2, RoundingMode.HALF_UP);
            if (importe.signum() == 0) {
                continue;
            }
            // El legacy suma el total aunque la línea no se agregue por colisión.
            totalContribuciones = totalContribuciones.add(importe);
            if (presentes.contains(aporte.cuenta())) {
                advertencias.add(AdvertenciaAsientoSueldos.de("CUENTA_COLISION_APORTE",
                        "La cuenta de aportes " + plano(aporte.cuenta())
                                + " ya se usa como cuenta de sueldos; no se agrega la línea",
                        aporte.cuenta()));
                continue;
            }
            lineas.add(AsientoSueldosLinea.de(aporte.cuenta(), nombre(contexto, aporte.cuenta()), (byte) 1,
                    importe, concepto));
            presentes.add(aporte.cuenta());
        }

        // 3. Carga manual ya guardada del asiento y ediciones del cliente
        agregarManuales(lineas, presentes, contexto.lineasExistentes(), contexto, advertencias);
        agregarManuales(lineas, presentes, contexto.lineasManuales(), contexto, advertencias);

        // 4. Sueldos a pagar y leyes sociales a pagar (Haber, siempre)
        agregarFijo(lineas, presentes, SUELDOS_A_PAGAR, nvl(contexto.totalNeto()), (byte) 0, concepto, contexto);
        agregarFijo(lineas, presentes, LEYES_SOCIALES_A_PAGAR, nvl(contexto.totalLeyesSociales()), (byte) 0,
                concepto, contexto);

        // 5. Retenciones y deducciones a pagar (Haber, según total por código)
        Map<BigDecimal, BigDecimal> porCuenta = new LinkedHashMap<>();
        for (CuentaFija fija : CUENTAS_FIJAS) {
            BigDecimal total = nvl(contexto.totalesPorCodigo().get(fija.codigoId()));
            BigDecimal actual = porCuenta.getOrDefault(fija.cuenta(), BigDecimal.ZERO);
            porCuenta.put(fija.cuenta(), fija.suma() ? actual.add(total) : actual.subtract(total));
        }
        for (CuentaFija fija : CUENTAS_FIJAS) {
            if (!fija.agregar()) {
                continue;
            }
            BigDecimal total = porCuenta.get(fija.cuenta());
            if (total == null || total.signum() <= 0) {
                continue;
            }
            agregarFijo(lineas, presentes, fija.cuenta(), total, (byte) 0, concepto, contexto);
        }

        // 6. Aranceles comunes: el legacy reutiliza el total residual del código 78 (leasing)
        BigDecimal residual = nvl(contexto.totalesPorCodigo().get(78));
        for (BigDecimal arancel : ARANCELES) {
            agregarFijo(lineas, presentes, arancel, residual, (byte) 0, concepto, contexto);
        }

        // 7. Ajuste por sueldos ajustados
        lineas = ajustar(lineas, contexto.sueldosOriginal(), contexto.sueldosAjustado(), advertencias);

        BigDecimal debe = sumar(lineas, (byte) 1);
        BigDecimal haber = sumar(lineas, (byte) 0);
        boolean cuadra = debe.compareTo(haber) == 0;
        if (!cuadra) {
            advertencias.add(AdvertenciaAsientoSueldos.de("ASIENTO_DESCUADRADO",
                    "El asiento no cuadra: Debe " + plano(debe) + " / Haber " + plano(haber)));
        }
        return new AsientoSueldosPropuesta(contexto.anho(), contexto.mes(), concepto, lineas, debe, haber,
                cuadra, totalSueldos, totalContribuciones, advertencias);
    }

    private static void agregarManuales(List<AsientoSueldosLinea> lineas, Set<BigDecimal> presentes,
            List<AsientoSueldosLinea> manuales, ContextoPropuestaSueldos contexto,
            List<AdvertenciaAsientoSueldos> advertencias) {
        if (manuales == null) {
            return;
        }
        for (AsientoSueldosLinea linea : manuales) {
            if (linea.numeroCuenta() == null || presentes.contains(linea.numeroCuenta())) {
                continue;
            }
            if (linea.importe() == null || linea.importe().signum() == 0) {
                continue;
            }
            BigDecimal importe = escalar(linea.importe());
            lineas.add(new AsientoSueldosLinea(linea.numeroCuenta(), nombre(contexto, linea.numeroCuenta()),
                    linea.debita() == null ? 0 : linea.debita(), importe,
                    linea.concepto() == null ? concepto(contexto) : linea.concepto(), false, importe));
            presentes.add(linea.numeroCuenta());
            avisarCuentaInexistente(contexto, linea.numeroCuenta(), advertencias);
        }
    }

    private static void agregarFijo(List<AsientoSueldosLinea> lineas, Set<BigDecimal> presentes,
            BigDecimal cuenta, BigDecimal importe, Byte debita, String concepto,
            ContextoPropuestaSueldos contexto) {
        if (presentes.contains(cuenta)) {
            return;
        }
        lineas.add(AsientoSueldosLinea.de(cuenta, nombre(contexto, cuenta), debita, escalar(importe), concepto));
        presentes.add(cuenta);
    }

    private static List<AsientoSueldosLinea> ajustar(List<AsientoSueldosLinea> lineas, BigDecimal original,
            BigDecimal ajustado, List<AdvertenciaAsientoSueldos> advertencias) {
        if (ajustado == null || ajustado.signum() == 0) {
            return lineas;
        }
        if (original == null || original.signum() == 0) {
            advertencias.add(AdvertenciaAsientoSueldos.de("SUELDOS_ORIGINAL_CERO",
                    "No se puede ajustar: los sueldos originales son cero"));
            return lineas;
        }
        BigDecimal factor = ajustado.divide(original, 10, RoundingMode.HALF_UP);
        List<AsientoSueldosLinea> resultantes = new ArrayList<>(lineas.size());
        for (AsientoSueldosLinea linea : lineas) {
            if (!linea.ajustable()) {
                resultantes.add(linea);
                continue;
            }
            BigDecimal importe = escalar(nvl(linea.importeOriginal()).multiply(factor));
            resultantes.add(new AsientoSueldosLinea(linea.numeroCuenta(), linea.nombreCuenta(), linea.debita(),
                    importe, linea.concepto(), true, linea.importeOriginal()));
        }
        return resultantes;
    }

    private static void avisarCuentaInexistente(ContextoPropuestaSueldos contexto, BigDecimal cuenta,
            List<AdvertenciaAsientoSueldos> advertencias) {
        if (contexto.cuentas() != null && !contexto.cuentas().containsKey(cuenta)) {
            advertencias.add(AdvertenciaAsientoSueldos.de("CUENTA_INEXISTENTE",
                    "La cuenta " + plano(cuenta) + " no existe en el plan de cuentas", cuenta));
        }
    }

    private static String nombre(ContextoPropuestaSueldos contexto, BigDecimal cuenta) {
        return contexto.cuentas() == null ? null : contexto.cuentas().get(cuenta);
    }

    private static String concepto(ContextoPropuestaSueldos contexto) {
        return "Sueldos " + String.format("%02d", contexto.mes()) + "/" + contexto.anho();
    }

    private static BigDecimal sumar(List<AsientoSueldosLinea> lineas, byte debita) {
        return lineas.stream()
                .filter(linea -> linea.debita() != null && linea.debita() == debita)
                .map(linea -> nvl(linea.importe()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static boolean esCero(BigDecimal valor) {
        return valor == null || valor.signum() == 0;
    }

    private static BigDecimal nvl(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private static BigDecimal escalar(BigDecimal valor) {
        return nvl(valor).setScale(2, RoundingMode.HALF_UP);
    }

    private static String plano(BigDecimal valor) {
        return valor == null ? "0" : valor.toPlainString();
    }

    /** Cuenta fija y código de {@code vw_total_mensual} que la alimenta. */
    private record CuentaFija(BigDecimal cuenta, int codigoId, boolean resta, boolean agregar) {
        boolean suma() {
            return !resta;
        }
    }
}
