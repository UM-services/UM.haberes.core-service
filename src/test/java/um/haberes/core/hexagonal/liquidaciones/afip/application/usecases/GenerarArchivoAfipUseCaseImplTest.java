package um.haberes.core.hexagonal.liquidaciones.afip.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ActividadPeriodoView;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out.ActividadGateway;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ItemLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.PersonaFiscalItemView;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out.ItemGateway;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out.LiquidacionAfipGateway;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.LiquidacionFiscalView;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.PersonaFiscalView;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ArchivoAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.VarianteAfip;

@ExtendWith(MockitoExtension.class)
class GenerarArchivoAfipUseCaseImplTest {

    private static final Integer ANHO = 2026;
    private static final Integer MES = 9;

    @Mock
    private ItemGateway itemGateway;

    @Mock
    private LiquidacionAfipGateway liquidacionCrossSlice;

    @Mock
    private ActividadGateway actividadGateway;

    @InjectMocks
    private GenerarArchivoAfipUseCaseImpl useCase;

    @Test
    void generaSicoreConRetencionYDevolucionYOmitaSinPersona() {
        when(itemGateway.porCodigos(List.of(81, 88, 90), ANHO, MES))
                .thenReturn(List.of(
                        item(1L, 81, "100.50", persona(1L, "20-12345678-9")),
                        item(2L, 88, "50.25", persona(2L, "20123456789")),
                        item(3L, 90, "10.00", null)));

        ArchivoAfip archivo = useCase.generar(ANHO, MES, VarianteAfip.SICORE);

        assertThat(archivo.getCantidad()).isEqualTo(2);
        assertThat(archivo.getOmitidos()).hasSize(1);
        assertThat(archivo.getOmitidos().get(0).getLegajoId()).isEqualTo(3L);
        assertThat(archivo.getOmitidos().get(0).getMotivo()).contains("CUIL");
        assertThat(archivo.getNombreArchivo()).isEqualTo("sicore-2026-09.txt");

        String[] lineas = archivo.getContenido().length == 0
                ? new String[0]
                : new String(archivo.getContenido(), java.nio.charset.Charset.forName("windows-1252"))
                        .split("\r\n");
        assertThat(lineas).hasSize(2);
        assertThat(lineas[0].substring(0, 2)).isEqualTo("07");
        assertThat(lineas[0].substring(78, 92)).isEqualTo("        100,50");
        assertThat(lineas[0].substring(205, 211)).isEqualTo("000101");
        assertThat(lineas[1].substring(0, 2)).isEqualTo("08");
        assertThat(lineas[1].substring(51, 65)).isEqualTo("         50,25");
        assertThat(lineas[1].substring(205, 211)).isEqualTo("000102");
    }

    @Test
    void generaRegistralDocenteSoloConActividadDocente() {
        when(liquidacionCrossSlice.porPeriodoFiscal(ANHO, MES)).thenReturn(List.of(
                liquidacion(1L, persona(1L, "20111111111")),
                liquidacion(2L, persona(2L, "20222222222")),
                liquidacion(3L, persona(3L, "20333333333"))));
        when(actividadGateway.porPeriodo(ANHO, MES)).thenReturn(List.of(
                actividad(1L, (byte) 1),
                actividad(2L, (byte) 0)));

        ArchivoAfip archivo = useCase.generar(ANHO, MES, VarianteAfip.REGISTRAL_DOCENTE);

        assertThat(archivo.getCantidad()).isEqualTo(1);
        assertThat(archivo.getOmitidos()).hasSize(1);
        assertThat(archivo.getOmitidos().get(0).getLegajoId()).isEqualTo(3L);
        assertThat(archivo.getOmitidos().get(0).getMotivo()).contains("actividad");
        assertThat(archivo.getNombreArchivo()).isEqualTo("registral-docente-2026-09.txt");

        String linea = new String(archivo.getContenido(), java.nio.charset.Charset.forName("windows-1252"));
        assertThat(linea).startsWith("01MR20111111111");
        assertThat(linea.substring(90, 100)).isEqualTo("   5555/55");
    }

    @Test
    void generaRegistralNoDocenteConConvenioYCategoria() {
        when(liquidacionCrossSlice.porPeriodoFiscal(ANHO, MES)).thenReturn(List.of(
                liquidacion(1L, persona(1L, "20111111111")),
                liquidacion(2L, persona(2L, "20222222222"))));
        when(actividadGateway.porPeriodo(ANHO, MES)).thenReturn(List.of(
                actividad(1L, (byte) 1),
                actividad(2L, (byte) 0)));

        ArchivoAfip archivo = useCase.generar(ANHO, MES, VarianteAfip.REGISTRAL_NO_DOCENTE);

        assertThat(archivo.getCantidad()).isEqualTo(1);
        assertThat(archivo.getOmitidos()).isEmpty();
        assertThat(archivo.getNombreArchivo()).isEqualTo("registral-no-docente-2026-09.txt");

        String linea = new String(archivo.getContenido(), java.nio.charset.Charset.forName("windows-1252"));
        assertThat(linea).startsWith("01MR20222222222");
        assertThat(linea.substring(90, 100)).isEqualTo("   0326/00");
        assertThat(linea.substring(100, 106)).isEqualTo("026519");
    }

    private ItemLiquidacionView item(Long legajoId, Integer codigoId, String importe, PersonaFiscalView persona) {
        PersonaFiscalItemView itemPersona = persona == null ? null : new PersonaFiscalItemView(
                persona.legajoId(), persona.cuil(), persona.apellido(), persona.nombre(), persona.estado(),
                persona.estadoAfip(), persona.situacionAfip(), persona.actividadAfip(),
                persona.localidadAfip(), persona.modeloContratacionAfip(), persona.obraSocial());
        return new ItemLiquidacionView(legajoId, ANHO, MES, codigoId, null, new BigDecimal(importe), itemPersona);
    }

    private LiquidacionFiscalView liquidacion(Long legajoId, PersonaFiscalView persona) {
        return new LiquidacionFiscalView(legajoId, persona);
    }

    private PersonaFiscalView persona(Long legajoId, String cuil) {
        return new PersonaFiscalView(legajoId, cuil, "Pérez", "Ana", 0, 0, 0, null, null, null, null);
    }

    private ActividadPeriodoView actividad(Long legajoId, byte docente) {
        return new ActividadPeriodoView(legajoId, docente);
    }
}
