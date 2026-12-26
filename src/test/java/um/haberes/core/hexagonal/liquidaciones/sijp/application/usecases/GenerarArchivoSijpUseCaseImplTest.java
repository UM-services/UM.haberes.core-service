package um.haberes.core.hexagonal.liquidaciones.sijp.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.ControlSijpGateway;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ItemLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.ItemGateway;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.LegajoControlSijpGateway;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.LegajoControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.NovedadFiscalView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.NovedadGateway;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.PersonaFiscalSijpView;
import um.haberes.core.hexagonal.liquidaciones.sijp.application.exception.SijpException;
import um.haberes.core.hexagonal.liquidaciones.sijp.application.exception.SijpSinControlException;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ArchivoSijp;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.VarianteSijp;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.layout.SijpLayout;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GenerarArchivoSijpUseCaseImplTest {

    private static final Integer ANHO = 2026;
    private static final Integer MES = 11;
    private static final Long LEGAJO = 1001L;
    private static final String CUIL = "20123456789";

    @Mock
    private LegajoControlSijpGateway legajoControlCrossSlice;

    @Mock
    private ControlSijpGateway controlCrossSlice;

    @Mock
    private ItemGateway itemGateway;

    @Mock
    private NovedadGateway novedadGateway;

    @InjectMocks
    private GenerarArchivoSijpUseCaseImpl useCase;

    private ControlSijpView control;
    private PersonaFiscalSijpView persona;
    private LegajoControlSijpView legajo;

    @BeforeEach
    void setUp() {
        control = control(ANHO, MES);
        persona = persona(CUIL);
        legajo = new LegajoControlSijpView(LEGAJO, persona);

        when(controlCrossSlice.porPeriodoSijp(ANHO, MES)).thenReturn(Optional.of(control));
        when(legajoControlCrossSlice.liquidadosSijp(ANHO, MES)).thenReturn(List.of(legajo));
        when(itemGateway.porPeriodo(ANHO, MES)).thenReturn(itemsNormales());
        when(novedadGateway.porCodigo(18, ANHO, MES)).thenReturn(List.of());
    }

    @Test
    void generaLaVarianteNormalConLasReglasDelLegacy() {
        ArchivoSijp archivo = useCase.generar(ANHO, MES, VarianteSijp.NORMAL);

        assertThat(archivo.getVariante()).isEqualTo(VarianteSijp.NORMAL);
        assertThat(archivo.getNombreArchivo()).isEqualTo("sijp-2026-11.txt");
        assertThat(archivo.getCantidad()).isEqualTo(1);
        assertThat(new String(archivo.getContenido(), SijpLayout.CHARSET_ANSI)).endsWith("\r\n");

        String linea = linea(archivo);
        assertThat(linea).hasSize(SijpLayout.LONGITUD_LINEA);
        assertThat(campo(linea, 1, 11)).isEqualTo(CUIL);
        assertThat(campo(linea, 12, 30)).isEqualTo("PEREZ, JUAN" + " ".repeat(19));
        assertThat(campo(linea, 70, 12)).isEqualTo("   110000,00");
        assertThat(campo(linea, 82, 12)).isEqualTo("   100000,00");
        assertThat(campo(linea, 189, 12)).isEqualTo("   100000,00");
        assertThat(campo(linea, 201, 12)).isEqualTo("   100000,00");
        assertThat(campo(linea, 213, 12)).isEqualTo("   100000,00");
        assertThat(campo(linea, 260, 12)).isEqualTo("    92000,00");
        assertThat(campo(linea, 272, 12)).isEqualTo("     8000,00");
        assertThat(campo(linea, 320, 9)).isEqualTo("    30,00");
        assertThat(campo(linea, 406, 12)).isEqualTo("     8000,00");
        assertThat(campo(linea, 464, 12)).isEqualTo("     7003,68");
        assertThat(campo(linea, 476, 12)).isEqualTo("     2000,00");
    }

    @Test
    void corrigeLosDiasTrabajadosConLaNovedad18() {
        when(novedadGateway.porCodigo(18, ANHO, MES)).thenReturn(List.of(novedad(new BigDecimal("2"))));

        ArchivoSijp archivo = useCase.generar(ANHO, MES, VarianteSijp.NORMAL);

        assertThat(campo(linea(archivo), 320, 9)).isEqualTo("    28,00");
    }

    @Test
    void laVarianteEtecDescuentaElAporteSolidarioDelBruto() {
        ArchivoSijp archivo = useCase.generar(ANHO, MES, VarianteSijp.ETEC);

        assertThat(archivo.getNombreArchivo()).isEqualTo("sijp-2026-11-etec.txt");

        String linea = linea(archivo);
        assertThat(campo(linea, 70, 12)).isEqualTo("    98000,00");
        assertThat(campo(linea, 189, 12)).isEqualTo("    98000,00");
        assertThat(campo(linea, 201, 12)).isEqualTo("    98000,00");
        assertThat(campo(linea, 213, 12)).isEqualTo("    98000,00");
        assertThat(campo(linea, 260, 12)).isEqualTo("    90000,00");
        assertThat(campo(linea, 406, 12)).isEqualTo("        0,00");
        assertThat(campo(linea, 464, 12)).isEqualTo("        0,00");
        assertThat(campo(linea, 476, 12)).isEqualTo("        0,00");
    }

    @Test
    void aplicaLosAjustesEtecAlLegajoConJubilacionSecundaria() {
        when(itemGateway.porPeriodo(ANHO, MES)).thenReturn(itemsConJubilacionSecundaria());

        ArchivoSijp archivo = useCase.generar(ANHO, MES, VarianteSijp.ETEC);

        String linea = linea(archivo);
        assertThat(campo(linea, 49, 3)).isEqualTo("038");
        assertThat(campo(linea, 237, 1)).isEqualTo("7");
        assertThat(campo(linea, 82, 12)).isEqualTo("        0,00");
        assertThat(campo(linea, 201, 12)).isEqualTo("        0,00");
        assertThat(campo(linea, 342, 12)).isEqualTo(campo(linea, 189, 12));
        assertThat(campo(linea, 391, 12)).isEqualTo(campo(linea, 189, 12));
        assertThat(campo(linea, 464, 12)).isEqualTo("        0,00");
    }

    @Test
    void enEtecSinJubilacionSecundariaMantieneElTipoDeEmpleadoNormal() {
        ArchivoSijp archivo = useCase.generar(ANHO, MES, VarianteSijp.ETEC);

        String linea = linea(archivo);
        assertThat(campo(linea, 49, 3)).isEqualTo("001");
        assertThat(campo(linea, 237, 1)).isEqualTo("1");
        assertThat(campo(linea, 342, 12)).isEqualTo("        0,00");
    }

    @Test
    void enEtecConCodigo29SinJubilacionSecundariaMantieneElTipoDeEmpleadoNormal() {
        when(itemGateway.porPeriodo(ANHO, MES)).thenReturn(List.of(
                item(96, "100000"), item(97, "10000"), item(3, "8000"), item(51, "2000"), item(29, "5000")));

        ArchivoSijp archivo = useCase.generar(ANHO, MES, VarianteSijp.ETEC);

        String linea = linea(archivo);
        assertThat(campo(linea, 49, 3)).isEqualTo("001");
        assertThat(campo(linea, 237, 1)).isEqualTo("1");
    }

    @Test
    void aplicaElCoeficienteDeUnComaCincoEnDiciembre() {
        ControlSijpView diciembre = new ControlSijpView(
                OffsetDateTime.of(2026, 12, 28, 0, 0, 0, 0, ZoneOffset.UTC),
                new BigDecimal("1000000"), new BigDecimal("100000"), new BigDecimal("1000000"), BigDecimal.ZERO);
        when(controlCrossSlice.porPeriodoSijp(2026, 12)).thenReturn(Optional.of(diciembre));
        when(legajoControlCrossSlice.liquidadosSijp(2026, 12)).thenReturn(List.of(legajo));
        when(itemGateway.porPeriodo(2026, 12)).thenReturn(List.of(
                item(96, "200000"), item(97, "0"), item(3, "0"), item(51, "0")));
        when(novedadGateway.porCodigo(18, 2026, 12)).thenReturn(List.of());

        ArchivoSijp archivo = useCase.generar(2026, 12, VarianteSijp.NORMAL);

        assertThat(campo(linea(archivo), 213, 12)).isEqualTo("   150000,00");
    }

    @Test
    void fallaSiElPeriodoNoTieneControl() {
        when(controlCrossSlice.porPeriodoSijp(ANHO, MES)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.generar(ANHO, MES, VarianteSijp.NORMAL))
                .isInstanceOf(SijpSinControlException.class)
                .hasMessageContaining("2026/11");
    }

    @Test
    void fallaSiNoHayLegajosLiquidados() {
        when(legajoControlCrossSlice.liquidadosSijp(ANHO, MES)).thenReturn(List.of());

        assertThatThrownBy(() -> useCase.generar(ANHO, MES, VarianteSijp.NORMAL))
                .isInstanceOf(SijpException.class)
                .hasMessageContaining("No hay legajos liquidados");
    }

    @Test
    void fallaSiUnLegajoNoTieneCuilValido() {
        conPersona(persona("123"));

        assertThatThrownBy(() -> useCase.generar(ANHO, MES, VarianteSijp.NORMAL))
                .isInstanceOf(SijpException.class)
                .hasMessageContaining("CUIL")
                .hasMessageContaining(String.valueOf(LEGAJO));
    }

    @Test
    void fallaSiUnLegajoNoTienePersona() {
        conPersona(null);

        assertThatThrownBy(() -> useCase.generar(ANHO, MES, VarianteSijp.NORMAL))
                .isInstanceOf(SijpException.class)
                .hasMessageContaining("sin persona")
                .hasMessageContaining(String.valueOf(LEGAJO));
    }

    @Test
    void normalizaElCuilConSeparadores() {
        conPersona(persona("20-12345678-9"));

        ArchivoSijp archivo = useCase.generar(ANHO, MES, VarianteSijp.NORMAL);

        assertThat(campo(linea(archivo), 1, 11)).isEqualTo("20123456789");
    }

    @Test
    void rechazaUnPeriodoInvalido() {
        assertThatThrownBy(() -> useCase.generar(1999, 11, VarianteSijp.NORMAL))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Año inválido");
        assertThatThrownBy(() -> useCase.generar(2026, 13, VarianteSijp.NORMAL))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Mes inválido");
    }

    private void conPersona(PersonaFiscalSijpView nuevaPersona) {
        persona = nuevaPersona;
        legajo = new LegajoControlSijpView(LEGAJO, persona);
        when(legajoControlCrossSlice.liquidadosSijp(ANHO, MES)).thenReturn(List.of(legajo));
    }

    private String linea(ArchivoSijp archivo) {
        return new String(archivo.getContenido(), SijpLayout.CHARSET_ANSI).split("\r\n")[0];
    }

    private String campo(String linea, int posicion, int largo) {
        return linea.substring(posicion - 1, posicion - 1 + largo);
    }

    private ControlSijpView control(Integer anho, Integer mes) {
        return new ControlSijpView(
                OffsetDateTime.of(anho, mes, 28, 0, 0, 0, 0, ZoneOffset.UTC),
                new BigDecimal("1000000"), new BigDecimal("1000000"), new BigDecimal("1000000"), BigDecimal.ZERO);
    }

    private PersonaFiscalSijpView persona(String cuil) {
        return new PersonaFiscalSijpView(LEGAJO, cuil, "PEREZ", "JUAN", 0, 1, 1, 1, 1, 1, 0L);
    }

    private List<ItemLiquidacionView> itemsNormales() {
        return List.of(item(96, "100000"), item(97, "10000"), item(3, "8000"), item(51, "2000"));
    }

    private List<ItemLiquidacionView> itemsConJubilacionSecundaria() {
        return List.of(item(96, "100000"), item(97, "10000"), item(3, "8000"), item(51, "2000"),
                item(70, "2000"));
    }

    private ItemLiquidacionView item(int codigoId, String importe) {
        return new ItemLiquidacionView(LEGAJO, ANHO, MES, codigoId, null, new BigDecimal(importe));
    }

    private NovedadFiscalView novedad(BigDecimal importe) {
        return new NovedadFiscalView(LEGAJO, null, importe);
    }
}
