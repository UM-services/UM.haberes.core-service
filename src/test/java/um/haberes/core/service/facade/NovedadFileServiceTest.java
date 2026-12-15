package um.haberes.core.service.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.function.Consumer;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FormulaError;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.exception.common.PlanillaInvalidaException;
import um.haberes.core.hexagonal.liquidaciones.codigo.application.service.CodigoService;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.service.NovedadService;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad;
import um.haberes.core.hexagonal.personas.persona.application.service.PersonaService;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.model.NovedadUploadEntity;
import um.haberes.core.service.NovedadUploadService;
import um.haberes.core.util.transfer.ErrorPlanilla;
import um.haberes.core.util.transfer.FileInfo;
import um.haberes.core.util.transfer.NovedadesTransferencia;

@ExtendWith(MockitoExtension.class)
class NovedadFileServiceTest {

    @Mock
    private NovedadService novedadService;
    @Mock
    private NovedadUploadService novedadUploadService;
    @Mock
    private CodigoService codigoService;
    @Mock
    private PersonaService personaService;

    @InjectMocks
    private NovedadFileService service;

    private static final String UPLOAD_FILENAME = "novedad-file-service-test.xlsx";

    @AfterEach
    void cleanup() throws IOException {
        Files.deleteIfExists(Path.of(UPLOAD_FILENAME));
    }

    private static Persona persona(Long legajoId) {
        return Persona.builder().legajoId(legajoId).build();
    }

    private static Sheet hojaConEncabezado(Workbook workbook, String name) {
        Sheet sheet = workbook.createSheet(name);
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("legajoID");
        header.createCell(1).setCellValue("codigoID");
        header.createCell(2).setCellValue("importe");
        return sheet;
    }

    private static Row fila(Sheet sheet, int rowNumber, double legajoId, double codigoId, Double importe) {
        Row row = sheet.createRow(rowNumber);
        row.createCell(0).setCellValue(legajoId);
        row.createCell(1).setCellValue(codigoId);
        if (importe != null) {
            row.createCell(2).setCellValue(importe);
        }
        return row;
    }

    private static FileInfo fileInfo(Consumer<Workbook> builder) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            builder.accept(workbook);
            workbook.write(output);
            return new FileInfo(UPLOAD_FILENAME, Base64.getEncoder().encodeToString(output.toByteArray()));
        }
    }

    @Test
    void upload_validaYGuardaFilasConAvisoDeLegajoInexistente() throws Exception {
        when(personaService.findAll()).thenReturn(List.of(persona(1001L)));
        FileInfo file = fileInfo(workbook -> {
            Sheet sheet = hojaConEncabezado(workbook, "Hoja1");
            fila(sheet, 1, 1001, 27, 1500.5);
            fila(sheet, 2, 999, 27, 100.0);
        });

        String response = service.upload(file, 2026, 11, false);

        assertTrue(response.contains("Legajo= 999 inexistente / Sheet= Hoja1"));
        ArgumentCaptor<List<NovedadUploadEntity>> captor = ArgumentCaptor.forClass(List.class);
        verify(novedadUploadService).reemplazarPendientes(captor.capture(), org.mockito.ArgumentMatchers.eq(false));
        List<NovedadUploadEntity> guardadas = captor.getValue();
        assertEquals(1, guardadas.size());
        NovedadUploadEntity guardada = guardadas.get(0);
        assertEquals(1001L, guardada.getLegajoId());
        assertEquals(27, guardada.getCodigoId());
        assertEquals(new BigDecimal("1500.50"), guardada.getImporte());
        assertEquals((byte) 1, guardada.getPendiente());
        verify(novedadUploadService, never()).deleteAllByPendiente(any());
        verify(novedadUploadService, never()).saveAll(anyList());
    }

    @Test
    void upload_importeVacioEsErrorBloqueanteYNoTocaElStaging() throws Exception {
        when(personaService.findAll()).thenReturn(List.of(persona(1001L), persona(2973L)));
        FileInfo file = fileInfo(workbook -> {
            Sheet sheet = hojaConEncabezado(workbook, "87 OSDE");
            fila(sheet, 1, 2973, 87, null);
            fila(sheet, 2, 1001, 87, 500.0);
        });

        PlanillaInvalidaException exception = assertThrows(PlanillaInvalidaException.class,
                () -> service.upload(file, 2026, 11, false));

        assertEquals(1, exception.getErrores().size());
        ErrorPlanilla error = exception.getErrores().get(0);
        assertEquals("87 OSDE", error.hoja());
        assertEquals(2, error.fila(), "fila visible en Excel");
        assertEquals("importe", error.columna());
        assertEquals(2973L, error.legajoId());
        assertEquals(87, error.codigoId());
        assertEquals("importe vacío", error.motivo());
        assertTrue(exception.getMessage().contains("1 error bloqueante"));

        verify(novedadUploadService, never()).reemplazarPendientes(anyList(), anyBoolean());
        verify(novedadUploadService, never()).deleteAllByPendiente(any());
        verify(novedadUploadService, never()).saveAll(anyList());
    }

    @Test
    void upload_acumulaErroresDeTextoYErrorDeExcelEnVariasHojas() throws Exception {
        when(personaService.findAll()).thenReturn(List.of(persona(1001L)));
        FileInfo file = fileInfo(workbook -> {
            Sheet importes = hojaConEncabezado(workbook, "Importes");
            Row texto = fila(importes, 1, 1001, 27, null);
            texto.createCell(2).setCellValue("abc");
            Row legajoInvalido = importes.createRow(2);
            legajoInvalido.createCell(0).setCellValue("X");
            legajoInvalido.createCell(1).setCellValue(27);
            legajoInvalido.createCell(2).setCellValue(100);

            Sheet codigos = hojaConEncabezado(workbook, "Codigos");
            Row errorExcel = fila(codigos, 1, 1001, 27, 100.0);
            Cell codigo = errorExcel.createCell(1);
            codigo.setCellErrorValue(FormulaError.NA.getCode());
            Row sinCodigo = codigos.createRow(2);
            sinCodigo.createCell(0).setCellValue(1001);
            sinCodigo.createCell(2).setCellValue(100);
        });

        PlanillaInvalidaException exception = assertThrows(PlanillaInvalidaException.class,
                () -> service.upload(file, 2026, 11, false));

        List<ErrorPlanilla> errores = exception.getErrores();
        assertEquals(4, errores.size());
        assertEquals("Importes", errores.get(0).hoja());
        assertEquals("importe no numérico", errores.get(0).motivo());
        assertEquals("legajoID no numérico", errores.get(1).motivo());
        assertEquals("Codigos", errores.get(2).hoja());
        assertTrue(errores.get(2).motivo().contains("#N/A"));
        assertEquals("codigoID vacío", errores.get(3).motivo());
        verify(novedadUploadService, never()).reemplazarPendientes(anyList(), anyBoolean());
    }

    @Test
    void upload_respetaColumnaDependenciaYRechazaValorInvalido() throws Exception {
        when(personaService.findAll()).thenReturn(List.of(persona(1001L)));
        FileInfo valido = fileInfo(workbook -> {
            Sheet sheet = hojaConEncabezado(workbook, "ConDependencia");
            sheet.getRow(0).createCell(3).setCellValue("dependenciaID");
            Row row = fila(sheet, 1, 1001, 27, 100.0);
            Cell dependencia = row.createCell(3);
            dependencia.setCellValue(5);
        });

        service.upload(valido, 2026, 11, false);

        ArgumentCaptor<List<NovedadUploadEntity>> captor = ArgumentCaptor.forClass(List.class);
        verify(novedadUploadService).reemplazarPendientes(captor.capture(), org.mockito.ArgumentMatchers.eq(false));
        assertEquals(5, captor.getValue().get(0).getDependenciaId());

        FileInfo invalido = fileInfo(workbook -> {
            Sheet sheet = hojaConEncabezado(workbook, "ConDependencia");
            sheet.getRow(0).createCell(3).setCellValue("dependenciaID");
            Row row = fila(sheet, 1, 1001, 27, 100.0);
            row.createCell(3).setCellValue("no-numero");
        });

        PlanillaInvalidaException exception = assertThrows(PlanillaInvalidaException.class,
                () -> service.upload(invalido, 2026, 11, false));
        assertEquals("dependenciaID no numérico", exception.getErrores().get(0).motivo());
    }

    private static Novedad novedad(Long legajoId, Integer anho, Integer mes, Integer codigoId, Long novedadId) {
        return Novedad.builder()
                .novedadId(novedadId)
                .legajoId(legajoId)
                .anho(anho)
                .mes(mes)
                .codigoId(codigoId)
                .dependenciaId(null)
                .importe(new BigDecimal("100.00"))
                .value("")
                .build();
    }

    @Test
    void transfer_copiaUnaVezPorClaveYReutilizaElIdDelDestino() {
        when(codigoService.findAllByTransferible((byte) 1))
                .thenReturn(List.of(Codigo.builder().codigoId(7).transferible((byte) 1).build()));
        // Destino: la clave del legajo 1001 ya existe con novedad_id 99.
        when(novedadService.findAllByPeriodo(2026, 11))
                .thenReturn(List.of(novedad(1001L, 2026, 11, 7, 99L)));
        // Origen: 1001 (existe en el destino), 1002 (nueva) y 1001 repetida (el único permite
        // duplicados con dependencia NULL).
        when(novedadService.findAllByCodigos(List.of(7), 2026, 10)).thenReturn(List.of(
                novedad(1001L, 2026, 10, 7, 501L),
                novedad(1002L, 2026, 10, 7, 502L),
                novedad(1001L, 2026, 10, 7, 503L)));

        NovedadesTransferencia resultado = service.transfer(2026, 11);

        assertEquals(1, resultado.nuevas());
        assertEquals(1, resultado.actualizadas());
        assertEquals(0, resultado.sinCambios());
        assertEquals(2, resultado.total());

        ArgumentCaptor<List<Novedad>> captor = ArgumentCaptor.forClass(List.class);
        verify(novedadService).saveAll(captor.capture());
        List<Novedad> guardadas = captor.getValue();
        assertEquals(2, guardadas.size());
        assertEquals(99L, guardadas.get(0).getNovedadId(), "la fila existente se actualiza por id");
        assertEquals(2026, guardadas.get(0).getAnho());
        assertEquals(11, guardadas.get(0).getMes());
        assertEquals("Transferido", guardadas.get(0).getObservaciones());
        assertEquals((byte) 1, guardadas.get(0).getImportado());
        assertEquals(null, guardadas.get(1).getNovedadId(), "la fila nueva se inserta");
    }

    @Test
    void transfer_reejecucionIdenticaNoEscribeNada() {
        when(codigoService.findAllByTransferible((byte) 1))
                .thenReturn(List.of(Codigo.builder().codigoId(7).transferible((byte) 1).build()));
        // Destino ya transferido: mismos importe/value, observaciones y flags que escribiría.
        Novedad yaTransferida = novedad(1001L, 2026, 11, 7, 99L);
        yaTransferida.setObservaciones("Transferido");
        yaTransferida.setImportado((byte) 1);
        when(novedadService.findAllByPeriodo(2026, 11)).thenReturn(List.of(yaTransferida));
        when(novedadService.findAllByCodigos(List.of(7), 2026, 10))
                .thenReturn(List.of(novedad(1001L, 2026, 10, 7, 501L)));

        NovedadesTransferencia resultado = service.transfer(2026, 11);

        assertEquals(0, resultado.nuevas());
        assertEquals(0, resultado.actualizadas());
        assertEquals(1, resultado.sinCambios());
        assertEquals(1, resultado.total());
        verify(novedadService, never()).saveAll(anyList());
    }

    @Test
    void transfer_sinCodigosTransferiblesNoConsultaNovedades() {
        when(codigoService.findAllByTransferible((byte) 1)).thenReturn(List.of());

        NovedadesTransferencia resultado = service.transfer(2026, 11);

        assertEquals(0, resultado.total());
        verify(novedadService, never()).findAllByPeriodo(any(), any());
        verify(novedadService, never()).findAllByCodigos(any(), any(), any());
        verify(novedadService, never()).saveAll(anyList());
    }
}
