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

import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ArchivoAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.VarianteAfip;
import um.haberes.core.hexagonal.liquidaciones.item.application.service.ItemService;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.application.service.LiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.model.ActividadEntity;
import um.haberes.core.service.ActividadService;

@ExtendWith(MockitoExtension.class)
class GenerarArchivoAfipUseCaseImplTest {

    private static final Integer ANHO = 2026;
    private static final Integer MES = 9;

    @Mock
    private ItemService itemService;

    @Mock
    private LiquidacionService liquidacionService;

    @Mock
    private ActividadService actividadService;

    @InjectMocks
    private GenerarArchivoAfipUseCaseImpl useCase;

    @Test
    void generaSicoreConRetencionYDevolucionYOmitaSinPersona() {
        when(itemService.getItemsByCodigo(81, ANHO, MES))
                .thenReturn(List.of(item(1L, 81, "100.50", persona(1L, "20-12345678-9"))));
        when(itemService.getItemsByCodigo(88, ANHO, MES))
                .thenReturn(List.of(item(2L, 88, "50.25", persona(2L, "20123456789"))));
        when(itemService.getItemsByCodigo(90, ANHO, MES))
                .thenReturn(List.of(item(3L, 90, "10.00", null)));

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
        when(liquidacionService.getLiquidacionesByPeriodo(ANHO, MES)).thenReturn(List.of(
                liquidacion(1L, persona(1L, "20111111111")),
                liquidacion(2L, persona(2L, "20222222222")),
                liquidacion(3L, persona(3L, "20333333333"))));
        when(actividadService.findAllByAnhoAndMes(ANHO, MES)).thenReturn(List.of(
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
        when(liquidacionService.getLiquidacionesByPeriodo(ANHO, MES)).thenReturn(List.of(
                liquidacion(1L, persona(1L, "20111111111")),
                liquidacion(2L, persona(2L, "20222222222"))));
        when(actividadService.findAllByAnhoAndMes(ANHO, MES)).thenReturn(List.of(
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

    private Item item(Long legajoId, Integer codigoId, String importe, Persona persona) {
        return Item.builder()
                .legajoId(legajoId)
                .codigoId(codigoId)
                .importe(new BigDecimal(importe))
                .persona(persona)
                .build();
    }

    private Liquidacion liquidacion(Long legajoId, Persona persona) {
        return Liquidacion.builder()
                .legajoId(legajoId)
                .persona(persona)
                .build();
    }

    private Persona persona(Long legajoId, String cuil) {
        return Persona.builder()
                .legajoId(legajoId)
                .apellido("Pérez")
                .nombre("Ana")
                .cuil(cuil)
                .build();
    }

    private ActividadEntity actividad(Long legajoId, byte docente) {
        ActividadEntity actividad = new ActividadEntity();
        actividad.setLegajoId(legajoId);
        actividad.setDocente(docente);
        return actividad;
    }
}
