package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPropuesta;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ContextoPropuestaSueldos;

class PropuestaAsientoSueldosBuilderTest {

    private static final BigDecimal SUELDOS_1 = new BigDecimal("100.1");
    private static final BigDecimal SUELDOS_2 = new BigDecimal("100.2");
    private static final BigDecimal APORTES_1 = new BigDecimal("200.1");
    private static final BigDecimal APORTES_2 = new BigDecimal("200.2");
    private static final BigDecimal MANUAL = new BigDecimal("300.1");

    private Map<BigDecimal, String> cuentas(BigDecimal... numeros) {
        Map<BigDecimal, String> cuentas = new HashMap<>();
        for (BigDecimal numero : numeros) {
            cuentas.put(numero, "Cuenta " + numero.toPlainString());
        }
        return cuentas;
    }

    private Map<Integer, BigDecimal> totales() {
        return Map.ofEntries(
                Map.entry(84, new BigDecimal("50")),
                Map.entry(77, new BigDecimal("10")),
                Map.entry(79, new BigDecimal("5")),
                Map.entry(81, new BigDecimal("20")),
                Map.entry(88, new BigDecimal("2")),
                Map.entry(87, new BigDecimal("7")),
                Map.entry(86, new BigDecimal("3")),
                Map.entry(80, new BigDecimal("4")),
                Map.entry(76, new BigDecimal("9")),
                Map.entry(89, new BigDecimal("6")),
                Map.entry(65, new BigDecimal("8")),
                Map.entry(78, new BigDecimal("11")));
    }

    private ContextoPropuestaSueldos contexto(List<AsientoSueldosLinea> existentes,
            List<AsientoSueldosLinea> manuales) {
        return new ContextoPropuestaSueldos(2026, 11, new BigDecimal("1000"), null,
                new BigDecimal("700"), new BigDecimal("100"), new BigDecimal("150"),
                List.of(
                        new ContextoPropuestaSueldos.SueldoImputado(SUELDOS_1, new BigDecimal("600")),
                        new ContextoPropuestaSueldos.SueldoImputado(SUELDOS_2, new BigDecimal("400"))),
                List.of(
                        new ContextoPropuestaSueldos.AporteImputado(APORTES_1, new BigDecimal("0.6")),
                        new ContextoPropuestaSueldos.AporteImputado(APORTES_2, new BigDecimal("0.4"))),
                totales(), existentes, manuales,
                cuentas(SUELDOS_1, SUELDOS_2, APORTES_1, APORTES_2, MANUAL,
                        PropuestaAsientoSueldosBuilder.SUELDOS_A_PAGAR,
                        PropuestaAsientoSueldosBuilder.LEYES_SOCIALES_A_PAGAR,
                        PropuestaAsientoSueldosBuilder.PRESTAMOS_SA,
                        PropuestaAsientoSueldosBuilder.EMBARGOS,
                        PropuestaAsientoSueldosBuilder.GANANCIAS,
                        PropuestaAsientoSueldosBuilder.DIFERENCIA_OSDE,
                        PropuestaAsientoSueldosBuilder.RETENCIONES_SOEME,
                        PropuestaAsientoSueldosBuilder.RETENCIONES_SADOP,
                        PropuestaAsientoSueldosBuilder.ANTICIPO_SUELDOS,
                        PropuestaAsientoSueldosBuilder.SEGURO_COLECTIVO,
                        PropuestaAsientoSueldosBuilder.ECI,
                        PropuestaAsientoSueldosBuilder.LEASING_FCJS,
                        new BigDecimal("30101010003"), new BigDecimal("30101020003"),
                        new BigDecimal("30101030003"), new BigDecimal("30101040003"),
                        new BigDecimal("30101070003"), new BigDecimal("30101080003"),
                        new BigDecimal("30101090003")));
    }

    private BigDecimal importe(AsientoSueldosPropuesta propuesta, String cuenta) {
        return propuesta.lineas().stream()
                .filter(linea -> linea.numeroCuenta().compareTo(new BigDecimal(cuenta)) == 0)
                .map(AsientoSueldosLinea::importe)
                .findFirst()
                .orElse(null);
    }

    @Test
    void proponeSueldosAportesCargaManualYCuentasFijas() {
        AsientoSueldosPropuesta propuesta = PropuestaAsientoSueldosBuilder.construir(contexto(
                List.of(new AsientoSueldosLinea(MANUAL, "Manual", (byte) 1, new BigDecimal("30"),
                        "Sueldos 11/2026", false, new BigDecimal("30"))),
                List.of()));

        assertThat(propuesta.concepto()).isEqualTo("Sueldos 11/2026");
        assertThat(propuesta.lineas()).hasSize(24);
        assertThat(importe(propuesta, "200.1")).isEqualByComparingTo("60.00");
        assertThat(importe(propuesta, "200.2")).isEqualByComparingTo("40.00");
        assertThat(importe(propuesta, "300.1")).isEqualByComparingTo("30.00");
        assertThat(importe(propuesta, "20101010002")).isEqualByComparingTo("700");
        assertThat(importe(propuesta, "20101010003")).isEqualByComparingTo("150");
        assertThat(importe(propuesta, "20101010007")).isEqualByComparingTo("50");
        assertThat(importe(propuesta, "20101010008")).isEqualByComparingTo("15");
        assertThat(importe(propuesta, "20101010009")).isEqualByComparingTo("18");
        assertThat(importe(propuesta, "20101010013")).isEqualByComparingTo("7");
        assertThat(importe(propuesta, "20101010016")).isEqualByComparingTo("3");
        assertThat(importe(propuesta, "20101010017")).isEqualByComparingTo("4");
        assertThat(importe(propuesta, "10202010001")).isEqualByComparingTo("9");
        assertThat(importe(propuesta, "20101010019")).isEqualByComparingTo("6");
        assertThat(importe(propuesta, "20101010020")).isEqualByComparingTo("8");
        assertThat(importe(propuesta, "40104020003")).isEqualByComparingTo("11");
        assertThat(propuesta.totalSueldos()).isEqualByComparingTo("1000");
        assertThat(propuesta.totalContribuciones()).isEqualByComparingTo("100");
        // Paridad D3.c: el asiento del legacy puede no cuadrar y se informa igual.
        assertThat(propuesta.cuadra()).isFalse();
        assertThat(propuesta.advertencias())
                .anySatisfy(advertencia -> assertThat(advertencia.codigo()).isEqualTo("ASIENTO_DESCUADRADO"));
    }

    @Test
    void arancelesUsanElResidualDelCodigo78() {
        AsientoSueldosPropuesta propuesta = PropuestaAsientoSueldosBuilder.construir(contexto(List.of(),
                List.of()));

        for (String arancel : List.of("30101010003", "30101020003", "30101030003", "30101040003",
                "30101070003", "30101080003", "30101090003")) {
            assertThat(importe(propuesta, arancel)).isEqualByComparingTo("11.00");
        }
    }

    @Test
    void arancelesSiguenUsandoElResidualAunqueElLeasingYaEstePresente() {
        AsientoSueldosPropuesta propuesta = PropuestaAsientoSueldosBuilder.construir(contexto(
                List.of(new AsientoSueldosLinea(PropuestaAsientoSueldosBuilder.LEASING_FCJS, "Leasing",
                        (byte) 0, new BigDecimal("99"), "Sueldos 11/2026", false, new BigDecimal("99"))),
                List.of()));

        assertThat(importe(propuesta, "40104020003")).isEqualByComparingTo("99");
        assertThat(importe(propuesta, "30101010003")).isEqualByComparingTo("11.00");
    }

    @Test
    void aporteQueColisionaConSueldoNoAgregaLineaPeroSumaAlTotal() {
        ContextoPropuestaSueldos contexto = new ContextoPropuestaSueldos(2026, 11, BigDecimal.ZERO, null,
                new BigDecimal("700"), new BigDecimal("100"), new BigDecimal("150"),
                List.of(new ContextoPropuestaSueldos.SueldoImputado(SUELDOS_1, new BigDecimal("600"))),
                List.of(new ContextoPropuestaSueldos.AporteImputado(SUELDOS_1, new BigDecimal("0.5"))),
                totales(), List.of(), List.of(), cuentas(SUELDOS_1));

        AsientoSueldosPropuesta propuesta = PropuestaAsientoSueldosBuilder.construir(contexto);

        assertThat(propuesta.lineas().stream()
                .filter(linea -> linea.numeroCuenta().compareTo(SUELDOS_1) == 0)
                .count()).isEqualTo(1);
        assertThat(propuesta.totalContribuciones()).isEqualByComparingTo("50");
        assertThat(propuesta.advertencias())
                .anySatisfy(advertencia -> assertThat(advertencia.codigo()).isEqualTo("CUENTA_COLISION_APORTE"));
    }

    @Test
    void ajustaSoloLasLineasAjustablesDesdeElImporteOriginal() {
        ContextoPropuestaSueldos contexto = new ContextoPropuestaSueldos(2026, 11, new BigDecimal("1000"),
                new BigDecimal("1100"), new BigDecimal("700"), new BigDecimal("100"), new BigDecimal("150"),
                List.of(
                        new ContextoPropuestaSueldos.SueldoImputado(SUELDOS_1, new BigDecimal("600")),
                        new ContextoPropuestaSueldos.SueldoImputado(SUELDOS_2, new BigDecimal("400"))),
                List.of(new ContextoPropuestaSueldos.AporteImputado(APORTES_1, new BigDecimal("1"))),
                totales(), List.of(), List.of(), cuentas(SUELDOS_1, SUELDOS_2, APORTES_1));

        AsientoSueldosPropuesta propuesta = PropuestaAsientoSueldosBuilder.construir(contexto);

        assertThat(importe(propuesta, "100.1")).isEqualByComparingTo("660.00");
        assertThat(importe(propuesta, "100.2")).isEqualByComparingTo("440.00");
        assertThat(importe(propuesta, "200.1")).isEqualByComparingTo("100.00");
        assertThat(propuesta.totalSueldos()).isEqualByComparingTo("1000");
    }

    @Test
    void noAjustaSiLosSueldosOriginalesSonCero() {
        ContextoPropuestaSueldos contexto = new ContextoPropuestaSueldos(2026, 11, BigDecimal.ZERO,
                new BigDecimal("1100"), new BigDecimal("700"), BigDecimal.ZERO, BigDecimal.ZERO,
                List.of(new ContextoPropuestaSueldos.SueldoImputado(SUELDOS_1, new BigDecimal("600"))),
                List.of(), Map.of(), List.of(), List.of(), cuentas(SUELDOS_1));

        AsientoSueldosPropuesta propuesta = PropuestaAsientoSueldosBuilder.construir(contexto);

        assertThat(importe(propuesta, "100.1")).isEqualByComparingTo("600.00");
        assertThat(propuesta.advertencias())
                .anySatisfy(advertencia -> assertThat(advertencia.codigo()).isEqualTo("SUELDOS_ORIGINAL_CERO"));
    }

    @Test
    void avisaCuentaInexistenteEnLaCargaManual() {
        ContextoPropuestaSueldos contexto = new ContextoPropuestaSueldos(2026, 11, BigDecimal.ZERO, null,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, List.of(), List.of(), Map.of(), List.of(),
                List.of(new AsientoSueldosLinea(new BigDecimal("999"), "Fantasma", (byte) 1,
                        new BigDecimal("10"), "Sueldos 11/2026", false, new BigDecimal("10"))),
                Map.of());

        AsientoSueldosPropuesta propuesta = PropuestaAsientoSueldosBuilder.construir(contexto);

        assertThat(propuesta.advertencias())
                .anySatisfy(advertencia -> assertThat(advertencia.codigo()).isEqualTo("CUENTA_INEXISTENTE"));
    }

    @Test
    void asientoCuadradoCuandoDebeYHaberCoinciden() {
        ContextoPropuestaSueldos contexto = new ContextoPropuestaSueldos(2026, 11, BigDecimal.ZERO, null,
                new BigDecimal("100"), BigDecimal.ZERO, BigDecimal.ZERO,
                List.of(new ContextoPropuestaSueldos.SueldoImputado(SUELDOS_1, new BigDecimal("100"))),
                List.of(), Map.of(), List.of(), List.of(),
                cuentas(SUELDOS_1, PropuestaAsientoSueldosBuilder.SUELDOS_A_PAGAR));

        AsientoSueldosPropuesta propuesta = PropuestaAsientoSueldosBuilder.construir(contexto);

        // El legacy agrega igual las cuentas de aranceles vacías y leyes sociales en cero;
        // con este contexto el Debe es 100 y el Haber 100 (sueldos a pagar).
        assertThat(propuesta.cuadra()).isTrue();
        assertThat(propuesta.lineas()).hasSizeGreaterThanOrEqualTo(9);
    }
}
