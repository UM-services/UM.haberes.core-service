package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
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

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.AcreditacionArchivoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LiquidacionAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.PersonaAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.layout.SantanderLayout;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.PrepararAcreditacionesUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionArchivoGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionBancariaGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.LiquidacionArchivoGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ExcluidoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoBancoView;

@ExtendWith(MockitoExtension.class)
class GenerarArchivoAcreditacionUseCaseImplTest {

    private static final String CBU = "072" + "0".repeat(19);
    private static final LocalDate FECHA_PAGO = LocalDate.of(2026, 11, 30);
    private static final OffsetDateTime FECHA_UTC = FECHA_PAGO.atStartOfDay().atOffset(ZoneOffset.UTC);

    @Mock
    private AcreditacionBancariaGateway acreditacionCrossSlice;

    @Mock
    private LiquidacionArchivoGateway liquidacionGateway;

    @Mock
    private AcreditacionArchivoGateway acreditacionGateway;

    @Mock
    private PrepararAcreditacionesUseCase prepararAcreditacionesUseCase;

    @InjectMocks
    private GenerarArchivoAcreditacionUseCaseImpl useCase;

    private ArchivoAcreditacionFiltro filtro;

    @BeforeEach
    void setUp() {
        filtro = ArchivoAcreditacionFiltro.builder()
                .anho(2026)
                .mes(11)
                .fechaPago(FECHA_PAGO)
                .numEnvio(1)
                .salida("T")
                .dependenciaId(0)
                .codigoId(0)
                .cci(false)
                .individual(false)
                .build();
    }

    @Test
    void generaElArchivoConLosAceptadosYDevuelveLosRechazos() {
        LegajoBancoView ok = legajoBanco(1L, CBU, new BigDecimal("1000.00"), "20123456789", 11L);
        LegajoBancoView excluido = legajoBanco(2L, CBU, new BigDecimal("500.00"), "27222222222", 22L);
        LegajoBancoView cbuInvalido = legajoBanco(3L, "072123", new BigDecimal("400.00"), "23333333333", 33L);
        when(acreditacionCrossSlice.legajosSantander("T", 2026, 11, 0)).thenReturn(List.of(ok, excluido, cbuInvalido));
        when(acreditacionCrossSlice.excluidosPorPeriodo(2026, 11))
                .thenReturn(List.of(new ExcluidoView(2L)));
        when(acreditacionGateway.porPeriodo(2026, 11))
                .thenReturn(Optional.of(AcreditacionArchivoView.builder().acreditacionId(5L).anho(2026).mes(11).acreditado((byte) 0).build()));

        ArchivoAcreditacion archivo = useCase.generarSantander(filtro);

        assertThat(archivo.getCantidad()).isEqualTo(1);
        assertThat(archivo.getTotal()).isEqualByComparingTo("1000.00");
        assertThat(archivo.isPeriodoAcreditado()).isTrue();
        assertThat(archivo.getNombreArchivo()).isEqualTo("santander-2026-11.txt");
        assertThat(archivo.getRechazos()).hasSize(2);
        assertThat(archivo.getRechazos()).extracting("motivo")
                .containsExactly("Excluido", "Error de CBU");
        assertThat(archivo.getRechazos()).extracting("legajoId").containsExactly(2L, 3L);

        String contenido = new String(archivo.getContenido(), SantanderLayout.CHARSET_ANSI);
        String[] lineas = contenido.split("\r\n");
        assertThat(lineas).hasSize(3);
        assertThat(lineas[0]).startsWith("H").hasSize(SantanderLayout.LONGITUD_LINEA);
        assertThat(lineas[0].substring(16, 18)).isEqualTo("01");
        assertThat(lineas[1]).startsWith("D").hasSize(SantanderLayout.LONGITUD_LINEA);
        assertThat(lineas[2]).startsWith("T").hasSize(SantanderLayout.LONGITUD_LINEA);
        assertThat(lineas[2].substring(16, 31)).isEqualTo("000000000100000");
        assertThat(lineas[2].substring(31, 38)).isEqualTo("0000001");

        verify(liquidacionGateway).acreditar(any(LiquidacionAcreditacion.class), eq(FECHA_UTC));
        verify(acreditacionGateway).actualizar(any(AcreditacionArchivoView.class));
        assertThat(archivo.getAdvertencias()).isNotEmpty();
    }

    @Test
    void usaAcuerdoYFormaDePagoDeCciEnOtrosBancos() {
        LegajoBancoView ok = legajoBanco(1L, "011" + "0".repeat(19), new BigDecimal("250.00"),
                "20123456789", 11L);
        when(acreditacionCrossSlice.legajosOtrosBancos("T", 2026, 11, 0)).thenReturn(List.of(ok));
        when(acreditacionCrossSlice.excluidosPorPeriodo(2026, 11)).thenReturn(List.of());
        when(acreditacionGateway.porPeriodo(2026, 11))
                .thenReturn(Optional.of(AcreditacionArchivoView.builder().acreditacionId(5L).anho(2026).mes(11).acreditado((byte) 0).build()));
        filtro.setCci(true);

        ArchivoAcreditacion archivo = useCase.generarOtrosBancos(filtro);

        String contenido = new String(archivo.getContenido(), SantanderLayout.CHARSET_ANSI);
        assertThat(contenido).contains("H30518594466" + "0" + "011" + "03");
        assertThat(archivo.getNombreArchivo()).isEqualTo("otrosbancos-2026-11-cci.txt");
    }

    @Test
    void fallaSiNoHayNingunLegajoParaAcreditar() {
        LegajoBancoView cbuInvalido = legajoBanco(3L, "072123", new BigDecimal("400.00"), "23333333333", 33L);
        when(acreditacionCrossSlice.legajosSantander("T", 2026, 11, 0)).thenReturn(List.of(cbuInvalido));
        when(acreditacionCrossSlice.excluidosPorPeriodo(2026, 11)).thenReturn(List.of());

        assertThatThrownBy(() -> useCase.generarSantander(filtro))
                .isInstanceOf(ArchivoAcreditacionException.class)
                .hasMessageContaining("Ningún legajo");

        verify(acreditacionGateway, never()).actualizar(any(AcreditacionArchivoView.class));
        verify(acreditacionGateway, never()).crear(any(AcreditacionArchivoView.class));
    }

    @Test
    void rechazaCuilInvalidoSinPerderElArchivo() {
        LegajoBancoView sinCuil = legajoBanco(4L, CBU, new BigDecimal("100.00"), "123", 44L);
        LegajoBancoView ok = legajoBanco(1L, CBU, new BigDecimal("100.00"), "20123456789", 11L);
        when(acreditacionCrossSlice.legajosSantander("T", 2026, 11, 0)).thenReturn(List.of(sinCuil, ok));
        when(acreditacionCrossSlice.excluidosPorPeriodo(2026, 11)).thenReturn(List.of());
        when(acreditacionGateway.porPeriodo(2026, 11))
                .thenReturn(Optional.of(AcreditacionArchivoView.builder().acreditacionId(5L).anho(2026).mes(11).acreditado((byte) 0).build()));

        ArchivoAcreditacion archivo = useCase.generarSantander(filtro);

        assertThat(archivo.getCantidad()).isEqualTo(1);
        assertThat(archivo.getRechazos()).extracting("motivo").containsExactly("Error de CUIL");
    }

    private static LegajoBancoView legajoBanco(Long legajoId, String cbu, BigDecimal acreditado, String cuil,
            Long liquidacionId) {
        PersonaAcreditacion persona = new PersonaAcreditacion(legajoId, BigDecimal.ZERO, "PEREZ", "JUAN",
                cuil, 1, "T");
        LiquidacionAcreditacion liquidacion = LiquidacionAcreditacion.builder()
                .liquidacionId(liquidacionId)
                .legajoId(legajoId)
                .anho(2026)
                .mes(11)
                .build();
        return new LegajoBancoView(null, legajoId, 2026, 11, cbu, BigDecimal.ZERO, BigDecimal.ZERO, (byte) 0,
                acreditado, persona, liquidacion);
    }
}
