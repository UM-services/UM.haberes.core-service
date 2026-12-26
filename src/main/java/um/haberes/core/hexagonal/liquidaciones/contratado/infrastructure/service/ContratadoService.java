package um.haberes.core.hexagonal.liquidaciones.contratado.infrastructure.service;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import um.haberes.core.hexagonal.cursos.cargo_tipo.domain.ports.in.GetAllCargoTiposUseCase;
import um.haberes.core.hexagonal.cursos.curso.domain.ports.in.GetAllCursosUseCase;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.ContratadoPersonaDto;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.CursoCargoContratadoDto;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.in.GenerarPlanillaContratadosUseCase;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.out.ContratadoPersonaGateway;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.out.CursoCargoContratadoGateway;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContratadoService implements GenerarPlanillaContratadosUseCase {
    private final Environment environment;
    private final ContratadoPersonaGateway contratadoPersonaGateway;
    private final CursoCargoContratadoGateway cursoCargoContratadoGateway;
    private final GetAllFacultadesUseCase getAllFacultadesUseCase;
    private final GetAllGeograficasUseCase getAllGeograficasUseCase;
    private final GetAllCursosUseCase getAllCursosUseCase;
    private final GetAllCargoTiposUseCase getAllCargoTiposUseCase;

    @Override
    public String generatePlanillaContratados(Integer anho, Integer mes) {
        String path = environment.getProperty("path.files");
        String filename = path + "contratados" + anho + String.format("%02d", mes) + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);
        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        Sheet sheet = book.createSheet("Contratados");
        Row row = null;
        int fila = 0;
        row = sheet.createRow(fila);
        this.setCellString(row, 0, "CUIT", styleBold);
        this.setCellString(row, 1, "Apellido, Nombre", styleBold);
        this.setCellString(row, 2, "Periodo", styleBold);
        this.setCellString(row, 3, "#Facultad", styleBold);
        this.setCellString(row, 4, "Facultad", styleBold);
        this.setCellString(row, 5, "#Sede", styleBold);
        this.setCellString(row, 6, "Sede", styleBold);
        this.setCellString(row, 7, "#CursoEntity", styleBold);
        this.setCellString(row, 8, "CursoEntity", styleBold);
        this.setCellString(row, 9, "#CargoEntity", styleBold);
        this.setCellString(row, 10, "CargoEntity", styleBold);
        this.setCellString(row, 11, "Horas", styleBold);
        this.setCellString(row, 12, "Dictado", styleBold);

        var facultades = getAllFacultadesUseCase.getAll().stream()
                .collect(Collectors.toMap(f -> f.getFacultadId(), f -> f));
        var geograficas = getAllGeograficasUseCase.getAllGeograficas().stream()
                .collect(Collectors.toMap(g -> g.getGeograficaId(), g -> g));
        var cursos = getAllCursosUseCase.getAllCursos().stream()
                .collect(Collectors.toMap(c -> c.getCursoId(), c -> c));
        var cargos = getAllCargoTiposUseCase.getAllCargoTipos().stream()
                .collect(Collectors.toMap(c -> c.getCargoTipoId(), c -> c));

        for (ContratadoPersonaDto contratadoPersona : contratadoPersonaGateway.findAll()) {
            for (CursoCargoContratadoDto cursoCargoContratado : cursoCargoContratadoGateway.findAllByPersona(
                    contratadoPersona.getPersonaId(), contratadoPersona.getDocumentoId(), anho, mes)) {
                var curso = cursos.get(cursoCargoContratado.getCursoId());
                var facultad = facultades.get(curso.getFacultadId());
                var geografica = geograficas.get(curso.getGeograficaId());
                var cargoTipo = cargos.get(cursoCargoContratado.getCargoTipoId());
                row = sheet.createRow(++fila);
                this.setCellString(row, 0, contratadoPersona.getCuit(), styleNormal);
                this.setCellString(row, 1, contratadoPersona.getApellido() + ", " + contratadoPersona.getNombre(), styleNormal);
                this.setCellString(row, 2, mes + "/" + anho, styleNormal);
                this.setCellInteger(row, 3, curso.getFacultadId(), styleNormal);
                this.setCellString(row, 4, facultad.getNombre(), styleNormal);
                this.setCellInteger(row, 5, curso.getGeograficaId(), styleNormal);
                this.setCellString(row, 6, geografica.getNombre(), styleNormal);
                this.setCellLong(row, 7, cursoCargoContratado.getCursoId(), styleNormal);
                this.setCellString(row, 8, curso.getNombre(), styleNormal);
                this.setCellInteger(row, 9, cursoCargoContratado.getCargoTipoId(), styleNormal);
                this.setCellString(row, 10, cargoTipo.getNombre(), styleNormal);
                this.setCellBigDecimal(row, 11, cursoCargoContratado.getHorasSemanales(), styleNormal);
                String dictado = "";
                if (curso.getAnual() == 1)
                    dictado = "Anual";
                if (curso.getSemestre1() == 1)
                    dictado = "1er Semestre";
                if (curso.getSemestre2() == 1)
                    dictado = "2do Semestre";
                this.setCellString(row, 12, dictado, styleNormal);
            }
        }
        for (int column = 0; column < sheet.getRow(0).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);
        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            log.debug(file.getAbsolutePath());
            book.close();
        } catch (Exception e) {
            log.debug("Processing ContratadoService.generatePlanillaContratados error: " + e.getMessage());
        }
        return filename;
    }

    private void setCellOffsetDateTime(Row row, int column, OffsetDateTime value, CellStyle style) {
        setCellString(row, column, DateTimeFormatter.ofPattern("dd-MM-yyyy").format(value), style);
    }
    private void setCellBigDecimal(Row row, int column, BigDecimal value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value.doubleValue());
        cell.setCellStyle(style);
    }
    private void setCellString(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
    private void setCellLong(Row row, int column, Long value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
    private void setCellInteger(Row row, int column, Integer value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
    private void setCellByte(Row row, int column, Byte value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}
