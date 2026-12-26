/**
 *
 */
package um.haberes.core.hexagonal.reportes.planillas.infrastructure.service;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetCuentaMovimientosExternosUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.ports.in.FindLegajoCargoClaseImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.ports.in.FindLegajoCategoriaImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.ports.in.FindLegajoCodigoImputacionesByLegajoAndCodigosUseCase;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.ports.in.GetAcreditacionByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.DeleteCargosNotInByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargosActivosByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetAllCategoriasUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasNoDocentesUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetAllCodigosUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetCodigoByIdUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetCodigosByCodigoIdsUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByCodigoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoIdsAndPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByAcreditadoUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesByCodigoUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesAcumuladasUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.SaveAllNovedadesUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetAllDependenciasUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetAllPersonasUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetNoDocentesUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasByLegajoIdsUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasBySemestreUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasLiquidablesUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasLiquidadosUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasOrderByDependenciaUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetLegajoCursoCantidadUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.GetLiquidacionAdicionalUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in.GetCodigoGrupoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetContactosByLegajoIdsUseCase;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseDetalleUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.in.LegajoBancoUseCase;
import um.haberes.core.util.Periodo;
import lombok.extern.slf4j.Slf4j;

/**
 * @author daniel
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SheetService {

    private final GetCargoLiquidacionesByLegajoUseCase getCargoLiquidacionesByLegajoUseCase;
    private final GetCargosActivosByPeriodoUseCase getCargosActivosByPeriodoUseCase;
    private final DeleteCargosNotInByPeriodoUseCase deleteCargosNotInByPeriodoUseCase;
    private final GetAllPersonasUseCase getAllPersonasUseCase;
    private final GetPersonasLiquidadosUseCase getPersonasLiquidadosUseCase;
    private final GetPersonasBySemestreUseCase getPersonasBySemestreUseCase;
    private final GetPersonasByLegajoIdsUseCase getPersonasByLegajoIdsUseCase;
    private final GetPersonasLiquidablesUseCase getPersonasLiquidablesUseCase;
    private final GetNoDocentesUseCase getNoDocentesUseCase;
    private final GetPersonasOrderByDependenciaUseCase getPersonasOrderByDependenciaUseCase;
    private final GetAllFacultadesUseCase getAllFacultadesUseCase;
    private final GetAllCategoriasUseCase getAllCategoriasUseCase;
    private final GetCategoriasNoDocentesUseCase getCategoriasNoDocentesUseCase;
    private final GetAllDependenciasUseCase getAllDependenciasUseCase;
    private final GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;
    private final GetLiquidacionesByAcreditadoUseCase getLiquidacionesByAcreditadoUseCase;
    private final GetAllCodigosUseCase getAllCodigosUseCase;
    private final GetCodigoByIdUseCase getCodigoByIdUseCase;
    private final GetCodigosByCodigoIdsUseCase getCodigosByCodigoIdsUseCase;
    private final GetItemsByPeriodoUseCase getItemsByPeriodoUseCase;
    private final GetItemsByCodigoUseCase getItemsByCodigoUseCase;
    private final GetItemsByLegajoIdsAndPeriodoUseCase getItemsByLegajoIdsAndPeriodoUseCase;
    private final GetNovedadesAcumuladasUseCase getNovedadesAcumuladasUseCase;
    private final GetNovedadesByCodigoUseCase getNovedadesByCodigoUseCase;
    private final SaveAllNovedadesUseCase saveAllNovedadesUseCase;
    private final GetAcreditacionByPeriodoUseCase getAcreditacionByPeriodoUseCase;
    private final GetLegajoCursoCantidadUseCase getLegajoCursoCantidadUseCase;
    private final CargoClaseDetalleUseCase cargoClaseDetalleService;
    private final GetLiquidacionAdicionalUseCase liquidacionAdicionalService;
    private final LegajoBancoUseCase legajoBancoService;
    private final GetContactosByLegajoIdsUseCase getContactosByLegajoIdsUseCase;
    private final Environment environment;
    private final FindLegajoCategoriaImputacionesByLegajoUseCase findLegajoCategoriaImputacionesByLegajoUseCase;
    private final FindLegajoCargoClaseImputacionesByLegajoUseCase findLegajoCargoClaseImputacionesByLegajoUseCase;
    private final FindLegajoCodigoImputacionesByLegajoAndCodigosUseCase findLegajoCodigoImputacionesByLegajoAndCodigosUseCase;
    private final GetCodigoGrupoUseCase codigoGrupoService;
    private final GetCuentaMovimientosExternosUseCase getCuentaMovimientosExternosUseCase;
    private final GetAllGeograficasUseCase getAllGeograficasUseCase;

    public String generateLiquidables() {
        String path = environment.getProperty("path.files");

        String filename = path + "liquidables.xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        Sheet sheet = book.createSheet("Liquidables");
        Row row = null;
        int fila = 0;
        row = sheet.createRow(fila);
        this.setCellString(row, 0, "Legajo", style_bold);
        this.setCellString(row, 1, "Apellido, Nombre", style_bold);
        this.setCellString(row, 2, "Estado", style_bold);
        this.setCellString(row, 3, "#DependenciaEntity", style_bold);
        this.setCellString(row, 4, "DependenciaEntity", style_bold);

        for (um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona : getPersonasLiquidablesUseCase.getPersonasLiquidables()) {
            row = sheet.createRow(++fila);
            this.setCellLong(row, 0, persona.getLegajoId(), style_normal);
            this.setCellString(row, 1, persona.getApellido() + ", " + persona.getNombre(), style_normal);
            this.setCellInteger(row, 2, persona.getEstado(), style_normal);
            var dependencia = persona.getDependencia();
            if (dependencia == null) {
                dependencia = new um.haberes.core.hexagonal.personas.persona.domain.model.DependenciaPersona();
            }
            this.setCellInteger(row, 3, dependencia.getDependenciaId(), style_normal);
            this.setCellString(row, 4, dependencia.getNombre(), style_normal);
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
            log.error(e.getMessage());
        }
        return filename;
    }

    public String generateCategorias() {
        String path = environment.getProperty("path.files");

        String filename = path + "categorias.xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        Sheet sheet = book.createSheet("Categorias");
        Row row;
        int fila = 0;
        row = sheet.createRow(fila);
        this.setCellString(row, 0, "categoria_id", style_bold);
        this.setCellString(row, 1, "nombre", style_bold);
        this.setCellString(row, 2, "basico", style_bold);
        this.setCellString(row, 3, "docente", style_bold);
        this.setCellString(row, 4, "no_docente", style_bold);
        this.setCellString(row, 5, "liquida_por_hora", style_bold);
        this.setCellString(row, 6, "estado_docente", style_bold);
        this.setCellString(row, 7, "etec_horas", style_bold);
        this.setCellString(row, 8, "puntos", style_bold);

        for (um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria categoria : getAllCategoriasUseCase.getAllCategorias()) {
            row = sheet.createRow(++fila);
            this.setCellInteger(row, 0, categoria.getCategoriaId(), style_bold);
            this.setCellString(row, 1, categoria.getNombre(), style_normal);
            this.setCellBigDecimal(row, 2, categoria.getBasico(), style_normal);
            this.setCellByte(row, 3, categoria.getDocente(), style_normal);
            this.setCellByte(row, 4, categoria.getNoDocente(), style_normal);
            this.setCellByte(row, 5, categoria.getLiquidaPorHora(), style_normal);
            this.setCellBigDecimal(row, 6, categoria.getEstadoDocente(), style_normal);
            this.setCellByte(row, 7, categoria.getEtecHoras(), style_normal);
            this.setCellBigDecimal(row, 8, categoria.getPuntos(), style_normal);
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String generateCargos(Integer anho, Integer mes) {
        // Depurar los cargos de legajos no liquidados
        List<Long> legajos = getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes, 0).stream()
                .map(um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion::getLegajoId).collect(Collectors.toList());
        log.debug("Legajos" + legajos);
        deleteCargosNotInByPeriodoUseCase.deleteCargosNotInByPeriodo(legajos, anho, mes);

        String path = environment.getProperty("path.files");

        String filename = path + "cargos" + anho + String.format("%02d", mes) + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        Sheet sheet = book.createSheet("Cargos");
        Row row;
        int fila = 0;
        row = sheet.createRow(fila);
        this.setCellString(row, 0, "Legajo", style_bold);
        this.setCellString(row, 1, "Apellido, Nombre", style_bold);
        this.setCellString(row, 2, "Periodo", style_bold);
        this.setCellString(row, 3, "#DependenciaEntity", style_bold);
        this.setCellString(row, 4, "DependenciaEntity", style_bold);
        this.setCellString(row, 5, "#CategoriaEntity", style_bold);
        this.setCellString(row, 6, "CategoriaEntity", style_bold);

        Map<Long, um.haberes.core.hexagonal.personas.persona.domain.model.Persona> personas = getPersonasByLegajoIdsUseCase.getPersonasByLegajoIds(legajos).stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.personas.persona.domain.model.Persona::getLegajoId, persona -> persona));

        Map<Integer, um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia> dependencias = getAllDependenciasUseCase.getAllDependencias().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia::getDependenciaId, dependencia -> dependencia));

        Map<Integer, um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria> categorias = getAllCategoriasUseCase.getAllCategorias().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria::getCategoriaId, categoria -> categoria));

        for (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion cargo : getCargosActivosByPeriodoUseCase.getCargosActivosByPeriodo(anho, mes)) {
            um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona = personas.get(cargo.getLegajoId());
            um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia dependencia = dependencias.get(cargo.getDependenciaId());
            um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria categoria = categorias.get(cargo.getCategoriaId());
            row = sheet.createRow(++fila);
            this.setCellLong(row, 0, cargo.getLegajoId(), style_normal);
            this.setCellString(row, 1, persona.getApellido() + ", " + persona.getNombre(), style_normal);
            this.setCellString(row, 2, mes + "/" + anho, style_normal);
            if (cargo.getDependenciaId() != null) {
                this.setCellInteger(row, 3, cargo.getDependenciaId(), style_normal);
                this.setCellString(row, 4, dependencia.getNombre(), style_normal);
            }
            this.setCellInteger(row, 5, cargo.getCategoriaId(), style_normal);
            this.setCellString(row, 6, categoria.getNombre(), style_normal);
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String generateItems(Integer anho, Integer mes) {
        List<um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> items = getItemsByPeriodoUseCase.getItemsByPeriodo(anho, mes, 1000000);
        List<Long> legajos = items.stream().map(um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item::getLegajoId).collect(Collectors.toList());
        List<um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo> codigos = getCodigosByCodigoIdsUseCase.getCodigosByCodigoIds(items.stream().map(um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item::getCodigoId).collect(Collectors.toList()));
        Map<String, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> mapItems = items.stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item::legajoKey, Function.identity(), (item, replacement) -> item));

        String path = environment.getProperty("path.files");

        String filename = path + "items" + anho + String.format("%02d", mes) + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        Sheet sheet = book.createSheet("Items");
        Row row = null;
        int fila = 0;
        row = sheet.createRow(fila);
        this.setCellString(row, 0, "Legajo", style_bold);
        this.setCellString(row, 1, "CUIL", style_bold);
        this.setCellString(row, 2, "Apellido, Nombre", style_bold);
        int columnaDatos = 3;
        int columna = columnaDatos;
        for (um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo codigo : codigos) {
            this.setCellString(row, columna++, codigo.getNombre() + " (" + codigo.getCodigoId() + ")", style_bold);
        }

        for (um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona : getPersonasByLegajoIdsUseCase.getPersonasByLegajoIds(legajos)) {
            row = sheet.createRow(++fila);
            this.setCellLong(row, 0, persona.getLegajoId(), style_normal);
            this.setCellString(row, 1, persona.getCuil(), style_normal);
            this.setCellString(row, 2, persona.getApellido() + ", " + persona.getNombre(), style_normal);
            columna = columnaDatos;
            for (um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo codigo : codigos) {
                String key = persona.getLegajoId() + "." + anho + "." + mes + "." + codigo.getCodigoId();
                if (mapItems.containsKey(key)) {
                    um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item item = mapItems.get(key);
                    this.setCellBigDecimal(row, columna, item.getImporte(), style_normal);
                }
                columna++;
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String generateCodigosNoDoc(Integer anho, Integer mes) {
        String path = environment.getProperty("path.files");

        String filename = path + "codigosnodoc" + anho + String.format("%02d", mes) + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);

        Sheet sheet = book.createSheet("Códigos");
        Row row = null;
        int fila = 0;
        int columna = 1;
        row = sheet.createRow(fila);
        this.setCellString(row, 0, "Legajo", style_normal);
        this.setCellString(row, 1, "Apellido, Nombre", style_normal);
        List<um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo> codigos = getAllCodigosUseCase.getAllCodigos();
        for (um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo codigo : codigos) {
            this.setCellString(row, ++columna, codigo.getNombre() + " (" + codigo.getCodigoId() + ")", style_normal);
        }

        List<um.haberes.core.hexagonal.personas.persona.domain.model.Persona> noDocentes = getNoDocentesUseCase.getNoDocentes(anho, mes);
        List<Long> legajoIdsNoDocentes = noDocentes.stream()
                .map(um.haberes.core.hexagonal.personas.persona.domain.model.Persona::getLegajoId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, Map<Integer, BigDecimal>> itemsPorLegajo = new HashMap<>();
        if (!legajoIdsNoDocentes.isEmpty()) {
            for (um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item item : getItemsByLegajoIdsAndPeriodoUseCase
                    .getItemsByLegajoIdsAndPeriodo(legajoIdsNoDocentes, anho, mes)) {
                itemsPorLegajo.computeIfAbsent(item.getLegajoId(), k -> new HashMap<>())
                        .put(item.getCodigoId(), item.getImporte());
            }
        }
        for (um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona : noDocentes) {
            row = sheet.createRow(++fila);
            this.setCellLong(row, 0, persona.getLegajoId(), style_normal);
            this.setCellString(row, 1, persona.getApellido() + ", " + persona.getNombre(), style_normal);
            Map<Integer, BigDecimal> items = itemsPorLegajo.getOrDefault(persona.getLegajoId(), Map.of());
            columna = 1;
            for (um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo codigo : codigos) {
                ++columna;
                if (items.containsKey(codigo.getCodigoId()))
                    this.setCellBigDecimal(row, columna, items.get(codigo.getCodigoId()), style_normal);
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String generateCategoriasNoDoc(Integer anho, Integer mes) {
        String path = environment.getProperty("path.files");

        String filename = path + "categoriasnodoc" + anho + String.format("%02d", mes) + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);

        Sheet sheet = book.createSheet("Categorías");
        Row row = null;
        int fila = 0;
        int columna = 1;
        row = sheet.createRow(fila);
        this.setCellString(row, 0, "Legajo", style_normal);
        this.setCellString(row, 1, "Apellido, Nombre", style_normal);
        List<um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria> categorias = getCategoriasNoDocentesUseCase.getCategoriasNoDocentes();
        for (um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria categoria : categorias) {
            this.setCellString(row, ++columna, categoria.getNombre() + " (" + categoria.getCategoriaId() + ")",
                    style_normal);
        }

        Set<Integer> categoriaIdsNoDocentes = new HashSet<>();
        for (um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria categoria : categorias) {
            if (categoria.getCategoriaId() != null) categoriaIdsNoDocentes.add(categoria.getCategoriaId());
        }
        Map<Long, Set<Integer>> categoriasPorLegajo = new HashMap<>();
        for (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion cargo
                : getCargoLiquidacionesByLegajoUseCase.getCargosByPeriodo(anho, mes)) {
            if (cargo.getLegajoId() != null && cargo.getCategoriaId() != null
                    && categoriaIdsNoDocentes.contains(cargo.getCategoriaId())) {
                categoriasPorLegajo.computeIfAbsent(cargo.getLegajoId(), k -> new HashSet<>()).add(cargo.getCategoriaId());
            }
        }
        for (um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona : getNoDocentesUseCase.getNoDocentes(anho, mes)) {
            row = sheet.createRow(++fila);
            this.setCellLong(row, 0, persona.getLegajoId(), style_normal);
            this.setCellString(row, 1, persona.getApellido() + ", " + persona.getNombre(), style_normal);
            Set<Integer> marcas = categoriasPorLegajo.getOrDefault(persona.getLegajoId(), Set.of());
            columna = 1;
            for (um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria categoria : categorias) {
                ++columna;
                if (marcas.contains(categoria.getCategoriaId()))
                    this.setCellString(row, columna, "*", style_normal);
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String comparativoCodigo(Integer codigoId, Integer anho, Integer mes) {
        String path = environment.getProperty("path.files");

        String filename = path + "codigo" + codigoId + "-" + anho + String.format("%02d", mes) + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);

        Sheet sheet = book.createSheet("Código " + codigoId);
        Row row = null;
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Código " + codigoId, style_normal);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Legajo", style_normal);
        this.setCellString(row, 1, "Apellido, Nombre", style_normal);
        this.setCellString(row, 2, "Liquidado", style_normal);
        this.setCellString(row, 3, "NovedadEntity", style_normal);
        this.setCellString(row, 4, "#Cantidad", style_normal);

        Map<Long, BigDecimal> items = getItemsByCodigoUseCase.getItemsByCodigo(codigoId, anho, mes).stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item::getLegajoId, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item::getImporte));
        List<um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadAcumulado> novedades = getNovedadesAcumuladasUseCase.findAllByCodigo(codigoId, anho, mes);
        Map<Long, BigDecimal> importes = novedades.stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadAcumulado::getLegajoId, um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadAcumulado::getImporte));
        Map<Long, Integer> cantidades = novedades.stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadAcumulado::getLegajoId, um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadAcumulado::getCantidad));

        for (um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona : getPersonasLiquidadosUseCase.getPersonasLiquidados(anho, mes)) {
            row = sheet.createRow(++fila);
            this.setCellLong(row, 0, persona.getLegajoId(), style_normal);
            this.setCellString(row, 1, persona.getApellido() + ", " + persona.getNombre(), style_normal);
            if (items.containsKey(persona.getLegajoId())) {
                this.setCellBigDecimal(row, 2, items.get(persona.getLegajoId()), style_normal);
            }
            if (importes.containsKey(persona.getLegajoId())) {
                this.setCellBigDecimal(row, 3, importes.get(persona.getLegajoId()), style_normal);
                this.setCellInteger(row, 4, cantidades.get(persona.getLegajoId()), style_normal);
            }
        }

        for (int column = 0; column < sheet.getRow(1).getPhysicalNumberOfCells(); column++)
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String simulasac(Integer anho, Integer semestre) {
        String path = environment.getProperty("path.files");

        String filename = path + "simulasac" + anho + String.format("%02d", semestre) + ".xlsx";

        int mesDesde = (semestre - 1) * 6 + 1;
        int mesHasta = semestre * 6;
        boolean simulaUltimo = false;
        if (getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mesHasta, 1).isEmpty()) {
            simulaUltimo = true;
            mesHasta--;
        }

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);

        Sheet sheet = book.createSheet("SAC");
        Row row = null;
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Legajo", style_normal);
        this.setCellString(row, 1, "Apellido, Nombre", style_normal);
        List<String> meses = null;
        if (semestre == 1)
            meses = List.of("Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio");
        if (semestre == 2)
            meses = List.of("Julio", "Agosto", "Setiembre", "Octubre", "Noviembre", "Diciembre");
        int columna = 1;
        assert meses != null;
        for (String mes : meses) {
            this.setCellString(row, ++columna, mes, style_normal);
            if (columna == 7 && simulaUltimo) {
                this.setCellString(row, columna, mes + "(*)", style_normal);
            }
        }
        this.setCellString(row, ++columna, "Mejor Bruto", style_normal);
        this.setCellString(row, ++columna, "SAC 50%", style_normal);
        this.setCellString(row, ++columna, "Adelanto SAC", style_normal);

        List<um.haberes.core.hexagonal.personas.persona.domain.model.Persona> personas =
                getPersonasBySemestreUseCase.getPersonasBySemestre(anho, semestre);
        Map<Long, Map<Integer, um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion>> liquidacionesPorLegajo =
                cargarLiquidacionesSemestrePorLegajo(personas, anho, mesDesde, mesHasta);
        Map<String, Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item>> itemsPorLegajoMes =
                cargarItemsSemestrePorLegajoMes(personas, liquidacionesPorLegajo, anho, mesDesde, mesHasta);
        for (um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona : personas) {
            Map<Integer, um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion> liquidaciones =
                    liquidacionesPorLegajo.getOrDefault(persona.getLegajoId(), Map.of());
            int cantidadMeses = 0;
            row = sheet.createRow(++fila);
            this.setCellLong(row, 0, persona.getLegajoId(), style_normal);
            this.setCellString(row, 1, persona.getApellido() + ", " + persona.getNombre(), style_normal);
            columna = 1;
            BigDecimal mejorBruto = BigDecimal.ZERO;
            BigDecimal brutoSimulado = BigDecimal.ZERO;
            BigDecimal asignacionPosgrado = BigDecimal.ZERO;
            BigDecimal asignacionPosgradoTotal = BigDecimal.ZERO;
            BigDecimal asignacionPosgradoProrrata = BigDecimal.ZERO;
            BigDecimal bruto = BigDecimal.ZERO;
            for (int mes = mesDesde; mes <= mesHasta; mes++) {
                Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> items = new HashMap<>();
                if (liquidaciones.containsKey(mes)) {
                    items = itemsPorLegajoMes.getOrDefault(persona.getLegajoId() + "." + mes, Map.of());
                }
                bruto = BigDecimal.ZERO;
                Integer codigoId = 96;
                if (items.containsKey(codigoId)) {
                    bruto = items.get(codigoId).getImporte();
                }
                codigoId = 22;
                if (items.containsKey(codigoId)) {
                    bruto = bruto.subtract(items.get(codigoId).getImporte()).setScale(2, RoundingMode.HALF_UP);
                }
                codigoId = 23;
                if (items.containsKey(codigoId)) {
                    bruto = bruto.subtract(items.get(codigoId).getImporte()).setScale(2, RoundingMode.HALF_UP);
                }
                codigoId = 25;
                if (items.containsKey(codigoId)) {
                    bruto = bruto.subtract(items.get(codigoId).getImporte()).setScale(2, RoundingMode.HALF_UP);
                }
                codigoId = 3;
                if (items.containsKey(codigoId)) {
                    bruto = bruto.subtract(items.get(codigoId).getImporte()).setScale(2, RoundingMode.HALF_UP);
                }
                codigoId = 25;
                if (items.containsKey(codigoId)) {
                    asignacionPosgradoTotal = asignacionPosgradoTotal.add(items.get(codigoId).getImporte()).setScale(2,
                            RoundingMode.HALF_UP);
                }
                BigDecimal importe25 = BigDecimal.ZERO;
                codigoId = 25;
                if (items.containsKey(codigoId)) {
                    importe25 = items.get(codigoId).getImporte();
                }
                this.setCellBigDecimal(row, ++columna, bruto.add(importe25), style_normal);
                if (mes == mesHasta) {
                    brutoSimulado = bruto;
                    asignacionPosgrado = importe25;
                }
                if (bruto.compareTo(mejorBruto) > 0)
                    mejorBruto = bruto;
                if (bruto.compareTo(BigDecimal.ZERO) > 0)
                    cantidadMeses++;
            }
            if (simulaUltimo) {
                if (bruto.compareTo(BigDecimal.ZERO) == 0) {
                    this.setCellBigDecimal(row, ++columna, BigDecimal.ZERO, style_normal);
                    mejorBruto = BigDecimal.ZERO;
                } else {
                    this.setCellBigDecimal(row, ++columna, brutoSimulado.add(asignacionPosgrado), style_normal);
                    asignacionPosgradoTotal = asignacionPosgradoTotal.add(asignacionPosgrado);
                    if (brutoSimulado.compareTo(BigDecimal.ZERO) > 0)
                        cantidadMeses++;
                }
            }
            if (cantidadMeses > 0) {
                if (mejorBruto.compareTo(BigDecimal.ZERO) > 0) {
                    asignacionPosgradoProrrata = asignacionPosgradoTotal.divide(new BigDecimal(cantidadMeses), 2,
                            RoundingMode.HALF_UP);
                    asignacionPosgradoProrrata = asignacionPosgradoProrrata.divide(new BigDecimal(6), 2,
                            RoundingMode.HALF_UP);
                    asignacionPosgradoProrrata = asignacionPosgradoProrrata.multiply(new BigDecimal(cantidadMeses));
                }
            } else {
                asignacionPosgradoProrrata = BigDecimal.ZERO;
            }
            this.setCellBigDecimal(row, ++columna, mejorBruto.add(asignacionPosgradoProrrata), style_normal);
            BigDecimal value = mejorBruto.divide(new BigDecimal(12), 2, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(cantidadMeses));
            value = value.add(asignacionPosgradoProrrata.divide(new BigDecimal(2), 2, RoundingMode.HALF_UP));
            this.setCellBigDecimal(row, ++columna, value, style_normal);
            value = value.multiply(new BigDecimal("0.83")).setScale(2, RoundingMode.HALF_UP);
            this.setCellBigDecimal(row, ++columna, value, style_normal);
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public void generasac(Integer anho, Integer semestre, Byte adelanto) {

        // Verifica que el período no esté acreditado para evitar reescrituras
        var acreditacion = getAcreditacionByPeriodoUseCase.getAcreditacionByPeriodo(anho, semestre * 6).orElse(null);
        if (acreditacion == null) {
            log.debug("Sin Registro ACREDITACION");
        } else if (acreditacion.getAcreditado() == 1) {
            return;
        }

        List<Long> exceptos = List.of(2084L, 2458L, 2017L, 1638L, 2023L, 1948L, 2022L, 1382L, 2604L, 2500L, 878L);

        int mesDesde = (semestre - 1) * 6 + 1;
        int mesHasta = semestre * 6;
        boolean simulaUltimo = false;
        if (getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mesHasta, 1).isEmpty()) {
            simulaUltimo = true;
            mesHasta--;
        }

        Integer codigoNovedad = adelanto == 1 ? 23 : 3;
        Map<Long, Long> novedadIdPorLegajo = new HashMap<>();
        for (um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad novedad
                : getNovedadesByCodigoUseCase.getNovedadesByCodigo(codigoNovedad, anho, semestre * 6)) {
            if (novedad.getDependenciaId() == null && novedad.getLegajoId() != null) {
                novedadIdPorLegajo.putIfAbsent(novedad.getLegajoId(), novedad.getNovedadId());
            }
        }
        List<um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad> novedades = new ArrayList<>();
        List<um.haberes.core.hexagonal.personas.persona.domain.model.Persona> personas =
                getPersonasBySemestreUseCase.getPersonasBySemestre(anho, semestre);
        Map<Long, Map<Integer, um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion>> liquidacionesPorLegajo =
                cargarLiquidacionesSemestrePorLegajo(personas, anho, mesDesde, mesHasta);
        Map<String, Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item>> itemsPorLegajoMes =
                cargarItemsSemestrePorLegajoMes(personas, liquidacionesPorLegajo, anho, mesDesde, mesHasta);
        for (um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona : personas) {
            Map<Integer, um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion> liquidaciones =
                    liquidacionesPorLegajo.getOrDefault(persona.getLegajoId(), Map.of());
            int cantidadMeses = 0;
            BigDecimal mejorBruto = BigDecimal.ZERO;
            BigDecimal brutoSimulado = BigDecimal.ZERO;
            BigDecimal asignacionPosgrado = BigDecimal.ZERO;
            BigDecimal asignacionPosgradoTotal = BigDecimal.ZERO;
            BigDecimal asignacionPosgradoProrrata = BigDecimal.ZERO;
            BigDecimal bruto = BigDecimal.ZERO;
            boolean descontar23 = !exceptos.contains(persona.getLegajoId());
            for (int mes = mesDesde; mes <= mesHasta; mes++) {
                Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> items = new HashMap<>();
                if (liquidaciones.containsKey(mes)) {
                    items = itemsPorLegajoMes.getOrDefault(persona.getLegajoId() + "." + mes, Map.of());
                }
                bruto = BigDecimal.ZERO;
                Integer codigoId = 96;
                if (items.containsKey(codigoId)) {
                    bruto = items.get(codigoId).getImporte();
                }
                codigoId = 22;
                if (items.containsKey(codigoId)) {
                    bruto = bruto.subtract(items.get(codigoId).getImporte()).setScale(2, RoundingMode.HALF_UP);
                }
                if (descontar23) {
                    codigoId = 23;
                    if (items.containsKey(codigoId)) {
                        bruto = bruto.subtract(items.get(codigoId).getImporte()).setScale(2, RoundingMode.HALF_UP);
                    }
                }
                codigoId = 25;
                if (items.containsKey(codigoId)) {
                    bruto = bruto.subtract(items.get(codigoId).getImporte()).setScale(2, RoundingMode.HALF_UP);
                }
                codigoId = 3;
                if (items.containsKey(codigoId)) {
                    bruto = bruto.subtract(items.get(codigoId).getImporte()).setScale(2, RoundingMode.HALF_UP);
                }
                codigoId = 25;
                if (items.containsKey(codigoId)) {
                    asignacionPosgradoTotal = asignacionPosgradoTotal.add(items.get(codigoId).getImporte()).setScale(2,
                            RoundingMode.HALF_UP);
                }
                if (mes == mesHasta) {
                    brutoSimulado = bruto;
                    codigoId = 25;
                    if (items.containsKey(codigoId)) {
                        asignacionPosgrado = items.get(codigoId).getImporte();
                    }
                }
                if (bruto.compareTo(mejorBruto) > 0)
                    mejorBruto = bruto;
                if (bruto.compareTo(BigDecimal.ZERO) > 0)
                    cantidadMeses++;
            }
            if (simulaUltimo) {
                if (bruto.compareTo(BigDecimal.ZERO) == 0) {
                    mejorBruto = BigDecimal.ZERO;
                } else {
                    asignacionPosgradoTotal = asignacionPosgradoTotal.add(asignacionPosgrado);
                    if (brutoSimulado.compareTo(BigDecimal.ZERO) > 0)
                        cantidadMeses++;
                }
            }
            if (cantidadMeses > 0) {
                if (mejorBruto.compareTo(BigDecimal.ZERO) > 0) {
                    asignacionPosgradoProrrata = asignacionPosgradoTotal.divide(new BigDecimal(cantidadMeses), 2,
                            RoundingMode.HALF_UP);
                    asignacionPosgradoProrrata = asignacionPosgradoProrrata.divide(new BigDecimal(6), 2,
                            RoundingMode.HALF_UP);
                    asignacionPosgradoProrrata = asignacionPosgradoProrrata.multiply(new BigDecimal(cantidadMeses));
                }
            } else {
                asignacionPosgradoProrrata = BigDecimal.ZERO;
            }
            BigDecimal aguinaldo = mejorBruto.divide(new BigDecimal(12), 2, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(cantidadMeses));
            aguinaldo = aguinaldo.add(asignacionPosgradoProrrata.divide(new BigDecimal(2), 2, RoundingMode.HALF_UP));

            if (aguinaldo.compareTo(BigDecimal.ZERO) > 0) {
                Integer codigoId = adelanto == 1 ? 23 : 3;
                BigDecimal importe = BigDecimal.ZERO;
                Long novedadId = novedadIdPorLegajo.get(persona.getLegajoId());
                importe = aguinaldo;
                if (adelanto == 1) {
                    importe = BigDecimal.valueOf(-0.83).multiply(aguinaldo).setScale(2, RoundingMode.HALF_UP);
                }
                novedades.add(new um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad(novedadId, persona.getLegajoId(), anho, semestre * 6, codigoId, null, importe,
                        "", "Generación Externa", (byte) 0, null, null, null, null));
            }
        }
        saveAllNovedadesUseCase.saveAllNovedades(novedades);
    }

    public String generateLegajoCursoCantidad(Integer anho, Integer mes) {
        String path = environment.getProperty("path.files");

        String filename = path + "docentes." + anho + "." + mes + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        Sheet sheet = book.createSheet("Docentes");
        Row row = null;
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Facultad", style_bold);
        this.setCellString(row, 1, "Sede", style_bold);
        this.setCellString(row, 2, "Legajo", style_bold);
        this.setCellString(row, 3, "Apellido, Nombre", style_bold);
        this.setCellString(row, 4, "Anuales", style_bold);
        this.setCellString(row, 5, "Semestre 1", style_bold);
        this.setCellString(row, 6, "Semestre 2", style_bold);
        this.setCellString(row, 7, "Bruto", style_bold);

        Map<Integer, um.haberes.core.hexagonal.facultad.domain.model.Facultad> facultades = getAllFacultadesUseCase.getAll().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.facultad.domain.model.Facultad::getFacultadId, facultad -> facultad));
        Map<Integer, um.haberes.core.hexagonal.geografica.domain.model.Geografica> geograficas = getAllGeograficasUseCase.getAllGeograficas().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.geografica.domain.model.Geografica::getGeograficaId, geografica -> geografica));
        List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.LegajoCursoCantidad> legajoCursos = getLegajoCursoCantidadUseCase.findAllByPeriodo(anho, mes);
        List<Long> legajoIds = legajoCursos.stream().map(um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.LegajoCursoCantidad::getLegajoId)
                .collect(Collectors.toList());
        Map<Long, um.haberes.core.hexagonal.personas.persona.domain.model.Persona> legajos = getPersonasByLegajoIdsUseCase.getPersonasByLegajoIds(legajoIds).stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.personas.persona.domain.model.Persona::getLegajoId, persona -> persona));
        Map<Long, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> items = getItemsByCodigoUseCase.getItemsByCodigo(96, anho, mes).stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item::getLegajoId, item -> item));
        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.LegajoCursoCantidad legajoCurso : legajoCursos) {
            row = sheet.createRow(++fila);
            this.setCellString(row, 0, facultades.get(legajoCurso.getFacultadId()).getNombre(), style_normal);
            this.setCellString(row, 1, geograficas.get(legajoCurso.getGeograficaId()).getNombre(), style_normal);
            this.setCellLong(row, 2, legajoCurso.getLegajoId(), style_normal);
            um.haberes.core.hexagonal.personas.persona.domain.model.Persona legajo = legajos.get(legajoCurso.getLegajoId());
            this.setCellString(row, 3, legajo.getApellido() + ", " + legajo.getNombre(), style_normal);
            this.setCellInteger(row, 4, legajoCurso.getAnuales(), style_normal);
            this.setCellInteger(row, 5, legajoCurso.getSemestre1(), style_normal);
            this.setCellInteger(row, 6, legajoCurso.getSemestre2(), style_normal);
            if (items.containsKey(legajoCurso.getLegajoId())) {
                this.setCellBigDecimal(row, 7, items.get(legajoCurso.getLegajoId()).getImporte(), style_normal);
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String generateBasicos(Integer anho, Integer mes) {
        String path = environment.getProperty("path.files");

        String filename = path + "basicos." + anho + "." + mes + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        Sheet sheet = book.createSheet("Básicos");
        Row row = null;
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, MessageFormat.format("Periodo: {0}/{1}", mes, anho), style_bold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Legajo", style_bold);
        this.setCellString(row, 1, "Apellido, Nombre", style_bold);
        this.setCellString(row, 2, "DependenciaEntity", style_bold);
        this.setCellString(row, 3, "#/ClaseEntity", style_bold);
        this.setCellString(row, 4, "Categoría/CargoEntity", style_bold);
        this.setCellString(row, 5, "Básico/Valor Hora", style_bold);
        this.setCellString(row, 6, "Horas Jornada", style_bold);
        this.setCellString(row, 7, "Jornada/Horas", style_bold);

        List<um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion> liquidaciones =
                getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes, 0);
        List<Long> legajoIdsBasicos = liquidaciones.stream()
                .map(um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion::getLegajoId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, List<um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion>> cargosPorLegajo =
                new HashMap<>();
        for (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion cargo
                : getCargoLiquidacionesByLegajoUseCase.getCargosByPeriodo(anho, mes)) {
            if (cargo.getLegajoId() != null) {
                cargosPorLegajo.computeIfAbsent(cargo.getLegajoId(), k -> new ArrayList<>()).add(cargo);
            }
        }
        Map<Long, List<um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle>> cargoClasesPorLegajo =
                new HashMap<>();
        if (!legajoIdsBasicos.isEmpty()) {
            for (um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle detalle
                    : cargoClaseDetalleService.findAllByLegajoIdsAndPeriodo(legajoIdsBasicos, anho, mes)) {
                if (detalle.getLegajoId() != null) {
                    cargoClasesPorLegajo.computeIfAbsent(detalle.getLegajoId(), k -> new ArrayList<>()).add(detalle);
                }
            }
        }
        Map<Long, List<um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional>> adicionalesPorLegajo =
                new HashMap<>();
        if (!legajoIdsBasicos.isEmpty()) {
            for (um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional adicional
                    : liquidacionAdicionalService.findAllByLegajoIdsAndPeriodo(legajoIdsBasicos, anho, mes)) {
                if (adicional.getLegajoId() != null) {
                    adicionalesPorLegajo.computeIfAbsent(adicional.getLegajoId(), k -> new ArrayList<>()).add(adicional);
                }
            }
        }
        um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo codigo =
                liquidaciones.isEmpty() ? null : getCodigoByIdUseCase.getCodigoById(981).orElseThrow();
        for (um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion : liquidaciones) {
            for (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion cargoLiquidacion
                    : cargosPorLegajo.getOrDefault(liquidacion.getLegajoId(), List.of())) {
                row = sheet.createRow(++fila);
                this.setCellLong(row, 0, liquidacion.getLegajoId(), style_normal);
                this.setCellString(row, 1, liquidacion.getPersona().getApellidoNombre(), style_normal);
                this.setCellString(row, 2, cargoLiquidacion.getDependencia().getNombre(), style_normal);
                this.setCellInteger(row, 3, cargoLiquidacion.getCategoriaId(), style_normal);
                this.setCellString(row, 4, cargoLiquidacion.getCategoriaNombre(), style_normal);
                this.setCellBigDecimal(row, 5, cargoLiquidacion.getCategoriaBasico(), style_normal);
                if (cargoLiquidacion.getHorasJornada().compareTo(BigDecimal.ZERO) > 0) {
                    this.setCellBigDecimal(row, 6, cargoLiquidacion.getHorasJornada(), style_normal);
                } else {
                    this.setCellInteger(row, 7, cargoLiquidacion.getJornada(), style_normal);
                }
            }
            for (um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle cargoClaseDetalle
                    : cargoClasesPorLegajo.getOrDefault(liquidacion.getLegajoId(), List.of())) {
                row = sheet.createRow(++fila);
                this.setCellLong(row, 0, liquidacion.getLegajoId(), style_normal);
                this.setCellString(row, 1, liquidacion.getPersona().getApellidoNombre(), style_normal);
                this.setCellString(row, 2, cargoClaseDetalle.getDependencia().getNombre(), style_normal);
                this.setCellString(row, 3, cargoClaseDetalle.getCargoClase().getClase().getNombre(), style_normal);
                this.setCellString(row, 4,
                        MessageFormat.format("{0} / {1}", cargoClaseDetalle.getCargoClase().getNombre(),
                                cargoClaseDetalle.getCargoClasePeriodo().getDescripcion()),
                        style_normal);
                this.setCellBigDecimal(row, 5, cargoClaseDetalle.getValorHora(), style_normal);
                this.setCellInteger(row, 7, cargoClaseDetalle.getHoras(), style_normal);
            }
            for (um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional liquidacionAdicional
                    : adicionalesPorLegajo.getOrDefault(liquidacion.getLegajoId(), List.of())) {
                row = sheet.createRow(++fila);
                this.setCellLong(row, 0, liquidacion.getLegajoId(), style_normal);
                this.setCellString(row, 1, liquidacion.getPersona().getApellidoNombre(), style_normal);
                this.setCellString(row, 2, liquidacionAdicional.getDependencia().getNombre(), style_normal);
                this.setCellInteger(row, 3, codigo.getCodigoId(), style_normal);
                this.setCellString(row, 4, codigo.getNombre(), style_normal);
                this.setCellBigDecimal(row, 5, liquidacionAdicional.getAdicional(), style_normal);
                this.setCellInteger(row, 7, 1, style_normal);
            }
        }

        for (int column = 0; column < sheet.getRow(1).getPhysicalNumberOfCells(); column++)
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String comparaConsecutivos(Integer anho, Integer mes) {
        String path = environment.getProperty("path.files");

        String filename = path + "consecutivos." + anho + "." + mes + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        Sheet sheet = book.createSheet("Comparativo");
        Row row = null;
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, MessageFormat.format("Periodo Actual: {0}/{1}", mes, anho), style_bold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "DependenciaEntity", style_bold);
        this.setCellString(row, 1, "Legajo", style_bold);
        this.setCellString(row, 2, "Apellido, Nombre", style_bold);
        this.setCellString(row, 3, "Bruto Anterior", style_bold);
        this.setCellString(row, 4, "1/2 SAC Anterior", style_bold);
        this.setCellString(row, 5, "Bruto Actual", style_bold);
        this.setCellString(row, 6, "1/2 SAC Actual", style_bold);
        this.setCellString(row, 7, "Bruto Diferencia", style_bold);
        this.setCellString(row, 8, "Porcentaje", style_bold);
        this.setCellString(row, 9, "Neto Anterior", style_bold);
        this.setCellString(row, 10, "1/2 SAC Anterior (Est)", style_bold);
        this.setCellString(row, 11, "Neto Actual", style_bold);
        this.setCellString(row, 12, "1/2 SAC Actual (Est)", style_bold);
        this.setCellString(row, 13, "Neto Diferencia", style_bold);
        Map<String, um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion> liquidacionMap = getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes, 0).stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion::key, liquidacion -> liquidacion));
        Map<String, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> aguinaldoMap = getItemsByCodigoUseCase.getItemsByCodigo(3, anho, mes).stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item::legajoKey, item -> item));
        Periodo periodo = Periodo.prevMonth(anho, mes);
        Map<String, um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion> liquidacionAnteriorMap = getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(periodo.getAnho(), periodo.getMes(), 0).stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion::key, liquidacion -> liquidacion));
        Map<String, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> aguinaldoAnteriorMap = getItemsByCodigoUseCase.getItemsByCodigo(3, periodo.getAnho(), periodo.getMes())
                .stream().collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item::legajoKey, item -> item));

        for (um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona : getPersonasOrderByDependenciaUseCase.getPersonasOrderByDependencia()) {
            boolean liquidado = false;
            um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion = null;
            um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacionAnterior = null;
            BigDecimal brutoAnterior = BigDecimal.ZERO;
            BigDecimal brutoActual = BigDecimal.ZERO;
            BigDecimal netoAnterior = BigDecimal.ZERO;
            BigDecimal netoActual = BigDecimal.ZERO;
            BigDecimal aguinaldoActual = BigDecimal.ZERO;
            BigDecimal aguinaldoAnterior = BigDecimal.ZERO;
            String key = persona.getLegajoId() + "." + anho + "." + mes;
            if (liquidacionMap.containsKey(key)) {
                liquidado = true;
                liquidacion = liquidacionMap.get(key);
                brutoActual = liquidacion.getTotalRemunerativo();
                netoActual = liquidacion.getTotalNeto();
            }
            key = persona.getLegajoId() + "." + periodo.getAnho() + "." + periodo.getMes();
            if (liquidacionAnteriorMap.containsKey(key)) {
                liquidado = true;
                liquidacionAnterior = liquidacionAnteriorMap.get(key);
                brutoAnterior = liquidacionAnterior.getTotalRemunerativo();
                netoAnterior = liquidacionAnterior.getTotalNeto();
            }
            key = persona.getLegajoId() + "." + anho + "." + mes + ".3";
            if (aguinaldoMap.containsKey(key)) {
                aguinaldoActual = aguinaldoMap.get(key).getImporte();
            }
            key = persona.getLegajoId() + "." + periodo.getAnho() + "." + periodo.getMes() + ".3";
            if (aguinaldoAnteriorMap.containsKey(key)) {
                aguinaldoAnterior = aguinaldoAnteriorMap.get(key).getImporte();
            }
            if (liquidado) {
                row = sheet.createRow(++fila);
                this.setCellString(row, 0, persona.getDependencia().getAcronimo(), style_normal);
                this.setCellLong(row, 1, persona.getLegajoId(), style_normal);
                this.setCellString(row, 2, persona.getApellidoNombre(), style_normal);
                this.setCellBigDecimal(row, 3, brutoAnterior, style_normal);
                this.setCellBigDecimal(row, 4, aguinaldoAnterior, style_normal);
                this.setCellBigDecimal(row, 5, brutoActual, style_normal);
                this.setCellBigDecimal(row, 6, aguinaldoActual, style_normal);
                this.setCellBigDecimal(row, 7, brutoActual.add(aguinaldoAnterior).subtract(brutoAnterior)
                        .subtract(aguinaldoActual).setScale(2, RoundingMode.HALF_UP), style_normal);
                BigDecimal porcentaje = BigDecimal.ZERO;
                if (brutoAnterior.subtract(aguinaldoAnterior).compareTo(BigDecimal.ZERO) != 0) {
                    BigDecimal numerador = brutoActual.subtract(aguinaldoActual).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal denominador = brutoAnterior.subtract(aguinaldoAnterior).setScale(2,
                            RoundingMode.HALF_UP);
                    porcentaje = numerador.divide(denominador, 4, RoundingMode.HALF_UP);
                    porcentaje = porcentaje.multiply(new BigDecimal("100.0")).setScale(4, RoundingMode.HALF_UP);
                    porcentaje = porcentaje.subtract(new BigDecimal("100.0"));
                }
                this.setCellBigDecimal(row, 8, porcentaje, style_normal);

                aguinaldoActual = aguinaldoActual.multiply(new BigDecimal("0.83")).setScale(2, RoundingMode.HALF_UP);
                aguinaldoAnterior = aguinaldoAnterior.multiply(new BigDecimal("0.83")).setScale(2, RoundingMode.HALF_UP);
                this.setCellBigDecimal(row, 9, netoAnterior, style_normal);
                this.setCellBigDecimal(row, 10, aguinaldoAnterior, style_normal);
                this.setCellBigDecimal(row, 11, netoActual, style_normal);
                this.setCellBigDecimal(row, 12, aguinaldoActual, style_normal);
                this.setCellBigDecimal(row, 13, netoActual.add(aguinaldoAnterior).subtract(netoAnterior)
                        .subtract(aguinaldoActual).setScale(2, RoundingMode.HALF_UP), style_normal);
            }
        }

        for (int column = 0; column < sheet.getRow(1).getPhysicalNumberOfCells(); column++)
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String generatePersonales() {
        String[] posgrados = {"Sin Posgrado", "Doctorado", "Maestría", "Especialización"};

        String path = environment.getProperty("path.files");

        String filename = path + "personales.xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        Sheet sheet = book.createSheet("Personales");
        Row row = null;
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Legajo", style_bold);
        this.setCellString(row, 1, "Documento", style_bold);
        this.setCellString(row, 2, "Apellido, Nombre", style_bold);
        this.setCellString(row, 3, "Nacimiento", style_bold);
        this.setCellString(row, 4, "Alta Docente", style_bold);
        this.setCellString(row, 5, "Ajuste Docente", style_bold);
        this.setCellString(row, 6, "Alta Administrativa", style_bold);
        this.setCellString(row, 7, "Ajuste Administrativo", style_bold);
        this.setCellString(row, 8, "Estado Civil", style_bold);
        this.setCellString(row, 9, "Reemplazo Desarraigo", style_bold);
        this.setCellString(row, 10, "Mitad Desarraigo", style_bold);
        this.setCellString(row, 11, "CUIL", style_bold);
        this.setCellString(row, 12, "Posgrado", style_bold);
        this.setCellString(row, 13, "Estado", style_bold);
        this.setCellString(row, 14, "Liquida", style_bold);
        this.setCellString(row, 15, "Estado AFIP", style_bold);
        this.setCellString(row, 16, "DependenciaEntity", style_bold);
        this.setCellString(row, 17, "Salida", style_bold);
        this.setCellString(row, 18, "Obra Social", style_bold);
        this.setCellString(row, 19, "ActividadEntity AFIP", style_bold);
        this.setCellString(row, 20, "Localidad AFIP", style_bold);
        this.setCellString(row, 21, "SituacionEntity AFIP", style_bold);
        this.setCellString(row, 22, "Modelo Contratación AFIP", style_bold);
        this.setCellString(row, 23, "CBU", style_bold);
        this.setCellString(row, 24, "Fijo", style_bold);
        this.setCellString(row, 25, "Porcentaje", style_bold);
        this.setCellString(row, 26, "Resto", style_bold);
        this.setCellString(row, 27, "e-mail Personal", style_bold);
        this.setCellString(row, 28, "e-mail Institucional", style_bold);

        List<um.haberes.core.hexagonal.personas.persona.domain.model.Persona> personasPersonales = getAllPersonasUseCase.getAllPersonas();
        List<Long> legajoIdsPersonales = personasPersonales.stream()
                .map(um.haberes.core.hexagonal.personas.persona.domain.model.Persona::getLegajoId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, um.haberes.core.hexagonal.personas.persona.domain.model.Contacto> contactosPorLegajo = new HashMap<>();
        if (!legajoIdsPersonales.isEmpty()) {
            for (um.haberes.core.hexagonal.personas.persona.domain.model.Contacto contacto
                    : getContactosByLegajoIdsUseCase.getContactosByLegajoIds(legajoIdsPersonales)) {
                if (contacto != null && contacto.getLegajoId() != null) {
                    contactosPorLegajo.putIfAbsent(contacto.getLegajoId(), contacto);
                }
            }
        }
        Map<Long, List<um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco>> bancoPorLegajo = new HashMap<>();
        if (!legajoIdsPersonales.isEmpty()) {
            for (um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco banco
                    : legajoBancoService.findHistorialBasicoByLegajoIds(legajoIdsPersonales)) {
                if (banco != null && banco.getLegajoId() != null) {
                    bancoPorLegajo.computeIfAbsent(banco.getLegajoId(), k -> new ArrayList<>()).add(banco);
                }
            }
        }
        for (um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona : personasPersonales) {
            um.haberes.core.hexagonal.personas.persona.domain.model.Contacto contacto =
                    contactosPorLegajo.getOrDefault(persona.getLegajoId(),
                            new um.haberes.core.hexagonal.personas.persona.domain.model.Contacto());
            row = sheet.createRow(++fila);
            this.setCellLong(row, 0, persona.getLegajoId(), style_normal);
            this.setCellBigDecimal(row, 1, persona.getDocumento(), style_normal);
            this.setCellString(row, 2, persona.getApellidoNombre(), style_normal);
            if (persona.getNacimiento() != null) {
                this.setCellOffsetDateTime(row, 3, persona.getNacimiento(), style_normal);
            }
            if (persona.getAltaDocente() != null) {
                this.setCellOffsetDateTime(row, 4, persona.getAltaDocente(), style_normal);
            }
            this.setCellInteger(row, 5, persona.getAjusteDocente(), style_normal);
            if (persona.getAltaAdministrativa() != null) {
                this.setCellOffsetDateTime(row, 6, persona.getAltaAdministrativa(), style_normal);
            }
            this.setCellInteger(row, 7, persona.getAjusteAdministrativo(), style_normal);
            this.setCellString(row, 8, persona.getEstadoCivil(), style_normal);
            this.setCellString(row, 9, persona.getReemplazoDesarraigo() == 1 ? "*" : "", style_normal);
            this.setCellString(row, 10, persona.getMitadDesarraigo() == 1 ? "*" : "", style_normal);
            this.setCellString(row, 11, persona.getCuil(), style_normal);
            this.setCellString(row, 12, posgrados[persona.getPosgrado()], style_normal);
            this.setCellInteger(row, 13, persona.getEstado(), style_normal);
            this.setCellString(row, 14, persona.getLiquida(), style_normal);
            this.setCellInteger(row, 15, persona.getEstadoAfip(), style_normal);
            if (persona.getDependenciaId() != null) {
                this.setCellString(row, 16, persona.getDependencia().getAcronimo(), style_normal);
            }
            this.setCellString(row, 17, persona.getSalida(), style_normal);
            if (persona.getObraSocial() != null) {
                this.setCellLong(row, 18, persona.getObraSocial(), style_normal);
            }
            if (persona.getActividadAfip() != null) {
                this.setCellInteger(row, 19, persona.getActividadAfip(), style_normal);
            }
            if (persona.getLocalidadAfip() != null) {
                this.setCellInteger(row, 20, persona.getLocalidadAfip(), style_normal);
            }
            this.setCellInteger(row, 21, persona.getSituacionAfip(), style_normal);
            if (persona.getModeloContratacionAfip() != null) {
                this.setCellInteger(row, 22, persona.getModeloContratacionAfip(), style_normal);
            }
            try {
                boolean first = true;
                List<um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco> historial =
                        bancoPorLegajo.getOrDefault(persona.getLegajoId(), List.of());
                if (!historial.isEmpty()) {
                    um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco legajoBanco =
                            historial.getFirst();
                    for (um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco banco : historial) {
                        if (!Objects.equals(banco.getAnho(), legajoBanco.getAnho())
                                || !Objects.equals(banco.getMes(), legajoBanco.getMes())) {
                            continue;
                        }
                        String flecha = "---> ";
                        if (first) {
                            first = false;
                        } else {
                            flecha = "^-->";
                            row = sheet.createRow(++fila);
                        }
                        this.setCellString(row, 23, flecha + banco.getCbu(), style_normal);
                        this.setCellBigDecimal(row, 24, banco.getFijo(), style_normal);
                        this.setCellBigDecimal(row, 25, banco.getPorcentaje(), style_normal);
                        this.setCellString(row, 26, banco.getResto() == 1 ? "*" : "", style_normal);
                    }
                }
            } catch (um.haberes.core.hexagonal.liquidaciones.legajo_banco.application.exception.LegajoBancoException e) {
                log.debug("Nothing to do");
            }
            this.setCellString(row, 27, contacto.getMailPersonal(), style_normal);
            this.setCellString(row, 28, contacto.getMailInstitucional(), style_normal);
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String comparaImputaciones(Integer anhoDesde, Integer mesDesde, Integer anhoHasta, Integer mesHasta) {

        String path = environment.getProperty("path.files");

        String filename = path + "personales.xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        Map<BigDecimal, um.haberes.core.hexagonal.contabilidad.externos.domain.model.Cuenta> cuentaMap = new HashMap<>();

        Sheet sheet = book.createSheet("Personales");
        Row row = null;
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Cuenta", style_bold);

        Map<String, Map> saldos = new HashMap<>();
        for (int anho = anhoDesde, mes = mesDesde, column = 1; Periodo.toLong(anho, mes) <= Periodo.toLong(anhoHasta, mesHasta); column++) {
            um.haberes.core.hexagonal.liquidaciones.acreditacion.domain.model.Acreditacion acreditacion = getAcreditacionByPeriodoUseCase.getAcreditacionByPeriodo(anho, mes).orElse(null);
            StringBuilder builder = new StringBuilder();
            builder.append(mes);
            builder.append(".");
            builder.append(anho);
            this.setCellString(row, column, builder.toString(), style_bold);
            Map<BigDecimal, um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento> cuentaMovimientoMap = null;
            Integer ordenContable = acreditacion.getOrdenContable();
            if (ordenContable != null && ordenContable > 0 && acreditacion.getFechaContable() != null) {
                cuentaMovimientoMap = getCuentaMovimientosExternosUseCase.findAllByAsiento(acreditacion.getFechaContable(), ordenContable).stream().collect(Collectors.toMap(um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento::getNumeroCuenta, cuentaMovimiento -> cuentaMovimiento));
                for (um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento cuentaMovimientoDto : cuentaMovimientoMap.values()) {
                    if (!cuentaMap.containsKey(cuentaMovimientoDto.getNumeroCuenta())) {
                        cuentaMap.put(cuentaMovimientoDto.getNumeroCuenta(), cuentaMovimientoDto.getCuentaDto());
                    }
                }
            }
            saldos.put(builder.toString(), cuentaMovimientoMap);
            Periodo next = Periodo.nextMonth(anho, mes);
            anho = next.getAnho();
            mes = next.getMes();
        }

        for (um.haberes.core.hexagonal.contabilidad.externos.domain.model.Cuenta cuenta : cuentaMap.values()) {
            row = sheet.createRow(++fila);
            StringBuilder builder = new StringBuilder();
            builder.append(cuenta.getNumeroCuenta());
            builder.append(" - ");
            builder.append(cuenta.getNombre());
            this.setCellString(row, 0, builder.toString(), style_normal);
            for (int anho = anhoDesde, mes = mesDesde, column = 1; Periodo.toLong(anho, mes) <= Periodo.toLong(anhoHasta, mesHasta); column++) {
                builder = new StringBuilder();
                builder.append(mes);
                builder.append(".");
                builder.append(anho);
                if (saldos.containsKey(builder.toString())) {
                    Map<BigDecimal, um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento> cuentaMovimientoMap = saldos.get(builder.toString());
                    if (cuentaMovimientoMap != null) {
                        if (cuentaMovimientoMap.containsKey(cuenta.getNumeroCuenta())) {
                            um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento cuentaMovimientoDto = cuentaMovimientoMap.get(cuenta.getNumeroCuenta());
                            BigDecimal importe = cuentaMovimientoDto.getImporte();
                            if (cuentaMovimientoDto.getDebita() == 0) {
                                importe = new BigDecimal(-1).multiply(importe).setScale(2, RoundingMode.HALF_UP);
                            }
                            this.setCellBigDecimal(row, column, importe, style_normal);
                        }
                    }
                }
                Periodo next = Periodo.nextMonth(anho, mes);
                anho = next.getAnho();
                mes = next.getMes();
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    public String cruceImputaciones(Integer anho, Integer mes) {

        String path = environment.getProperty("path.files");

        String filename = path + "cruce.xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        // Codigos Remunerativos
        List<Integer> codigoIdRemunerativos = codigoGrupoService.findAllByRemunerativo((byte) 1).stream().map(um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo::getCodigoId).collect(Collectors.toList());
        List<Integer> codigoIdNoRemunerativos = codigoGrupoService.findAllByNoRemunerativo((byte) 1).stream().map(um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo::getCodigoId).collect(Collectors.toList());

        Sheet sheet = book.createSheet("Acreditados");
        Row row = null;
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Legajo", style_bold);
        this.setCellString(row, 1, "Apellido, Nombre", style_bold);
        this.setCellString(row, 2, "Cargos", style_bold);
        this.setCellString(row, 3, "Cargos Imputacion Basico", style_bold);
        this.setCellString(row, 4, "Cargos Imputacion Antigüedad", style_bold);
        this.setCellString(row, 5, "Cargos ClaseEntity", style_bold);
        this.setCellString(row, 6, "Cargos ClaseEntity Imputacion Basico", style_bold);
        this.setCellString(row, 7, "Cargos ClaseEntity Imputacion Antigüedad", style_bold);
        this.setCellString(row, 8, "Basico LiquidacionEntity", style_bold);
        this.setCellString(row, 9, "Diferencia Basico", style_bold);
        this.setCellString(row, 10, "Antigüedad LiquidacionEntity", style_bold);
        this.setCellString(row, 11, "Diferencia Antigüedad", style_bold);
        this.setCellString(row, 12, "Codigos Imputacion Remunerativos", style_bold);
        this.setCellString(row, 13, "Codigos Imputacion No Remunerativos", style_bold);
        this.setCellString(row, 14, "Remunerativos LiquidacionEntity", style_bold);
        this.setCellString(row, 15, "Diferencia Remunerativos", style_bold);
        this.setCellString(row, 16, "No Remunerativos LiquidacionEntity", style_bold);
        this.setCellString(row, 17, "Diferencia No Remunerativos", style_bold);

        List<Integer> codigoIdRemunerativosSinBasico = codigoIdRemunerativos.stream()
                .filter(codigoId -> codigoId > 2).toList();
        List<um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion> liquidacionesCruce =
                getLiquidacionesByAcreditadoUseCase.getLiquidacionesByAcreditado(anho, mes);
        List<Long> legajoIdsCruce = liquidacionesCruce.stream()
                .map(um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion::getLegajoId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item>> itemsPorLegajoCruce =
                new HashMap<>();
        if (!legajoIdsCruce.isEmpty()) {
            for (um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item item
                    : getItemsByLegajoIdsAndPeriodoUseCase.getItemsByLegajoIdsAndPeriodo(legajoIdsCruce, anho, mes)) {
                if (item.getLegajoId() != null) {
                    itemsPorLegajoCruce.computeIfAbsent(item.getLegajoId(), k -> new HashMap<>())
                            .put(item.getCodigoId(), item);
                }
            }
        }
        Map<Long, List<um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion>> cargosPorLegajoCruce =
                new HashMap<>();
        for (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion cargo
                : getCargoLiquidacionesByLegajoUseCase.getCargosByPeriodo(anho, mes)) {
            if (cargo.getLegajoId() != null) {
                cargosPorLegajoCruce.computeIfAbsent(cargo.getLegajoId(), k -> new ArrayList<>()).add(cargo);
            }
        }
        Map<Long, List<um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.model.LegajoCategoriaImputacion>> imputacionesCategoriaPorLegajo =
                new HashMap<>();
        Map<Long, List<um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle>> cargosClasePorLegajo =
                new HashMap<>();
        Map<Long, List<um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.model.LegajoCargoClaseImputacion>> imputacionesCargoClasePorLegajo =
                new HashMap<>();
        Map<Long, List<um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion>> imputacionesCodigoRemunerativosPorLegajo =
                new HashMap<>();
        Map<Long, List<um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion>> imputacionesCodigoNoRemunerativosPorLegajo =
                new HashMap<>();
        if (!legajoIdsCruce.isEmpty()) {
            for (um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.model.LegajoCategoriaImputacion imputacion
                    : findLegajoCategoriaImputacionesByLegajoUseCase
                            .findLegajoCategoriaImputacionesByLegajos(legajoIdsCruce, anho, mes)) {
                if (imputacion.getLegajoId() != null) {
                    imputacionesCategoriaPorLegajo.computeIfAbsent(imputacion.getLegajoId(), k -> new ArrayList<>()).add(imputacion);
                }
            }
            for (um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle detalle
                    : cargoClaseDetalleService.findAllByLegajoIdsAndPeriodo(legajoIdsCruce, anho, mes)) {
                if (detalle.getLegajoId() != null) {
                    cargosClasePorLegajo.computeIfAbsent(detalle.getLegajoId(), k -> new ArrayList<>()).add(detalle);
                }
            }
            for (um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.model.LegajoCargoClaseImputacion imputacion
                    : findLegajoCargoClaseImputacionesByLegajoUseCase
                            .findLegajoCargoClaseImputacionesByLegajos(legajoIdsCruce, anho, mes)) {
                if (imputacion.getLegajoId() != null) {
                    imputacionesCargoClasePorLegajo.computeIfAbsent(imputacion.getLegajoId(), k -> new ArrayList<>()).add(imputacion);
                }
            }
            for (um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion imputacion
                    : findLegajoCodigoImputacionesByLegajoAndCodigosUseCase
                            .findLegajoCodigoImputacionesByLegajosAndCodigos(legajoIdsCruce, anho, mes,
                                    codigoIdRemunerativos)) {
                if (imputacion.getLegajoId() != null) {
                    imputacionesCodigoRemunerativosPorLegajo.computeIfAbsent(imputacion.getLegajoId(), k -> new ArrayList<>()).add(imputacion);
                }
            }
            for (um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion imputacion
                    : findLegajoCodigoImputacionesByLegajoAndCodigosUseCase
                            .findLegajoCodigoImputacionesByLegajosAndCodigos(legajoIdsCruce, anho, mes,
                                    codigoIdNoRemunerativos)) {
                if (imputacion.getLegajoId() != null) {
                    imputacionesCodigoNoRemunerativosPorLegajo.computeIfAbsent(imputacion.getLegajoId(), k -> new ArrayList<>()).add(imputacion);
                }
            }
        }
        for (int indiceLiquidacion = 0; indiceLiquidacion < liquidacionesCruce.size(); indiceLiquidacion++) {
            um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion =
                    liquidacionesCruce.get(indiceLiquidacion);
            Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> itemMap =
                    itemsPorLegajoCruce.getOrDefault(liquidacion.getLegajoId(), Map.of());
            BigDecimal totalCargos = BigDecimal.ZERO;
            for (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion cargoLiquidacion
                    : cargosPorLegajoCruce.getOrDefault(liquidacion.getLegajoId(), List.of())) {
                BigDecimal multiplicador = new BigDecimal(cargoLiquidacion.getJornada());
                if (cargoLiquidacion.getHorasJornada().compareTo(BigDecimal.ZERO) > 0) {
                    multiplicador = cargoLiquidacion.getHorasJornada();
                }
                totalCargos = totalCargos.add(cargoLiquidacion.getCategoriaBasico().multiply(multiplicador)).setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal totalCargosBasicoImputacion = BigDecimal.ZERO;
            BigDecimal totalCargosAntiguedadImputacion = BigDecimal.ZERO;
            for (um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.model.LegajoCategoriaImputacion legajoCategoriaImputacion
                    : imputacionesCategoriaPorLegajo.getOrDefault(liquidacion.getLegajoId(), List.of())) {
                totalCargosBasicoImputacion = totalCargosBasicoImputacion.add(legajoCategoriaImputacion.getBasico()).setScale(2, RoundingMode.HALF_UP);
                totalCargosAntiguedadImputacion = totalCargosAntiguedadImputacion.add(legajoCategoriaImputacion.getAntiguedad()).setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal totalCargosClase = BigDecimal.ZERO;
            for (um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle cargoClaseDetalle
                    : cargosClasePorLegajo.getOrDefault(liquidacion.getLegajoId(), List.of())) {
                totalCargosClase = totalCargosClase.add(cargoClaseDetalle.getValorHora().multiply(new BigDecimal(cargoClaseDetalle.getHoras()))).setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal totalCargosClaseBasicoImputacion = BigDecimal.ZERO;
            BigDecimal totalCargosClaseAntiguedadImputacion = BigDecimal.ZERO;
            for (um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.model.LegajoCargoClaseImputacion legajoCargoClaseImputacion
                    : imputacionesCargoClasePorLegajo.getOrDefault(liquidacion.getLegajoId(), List.of())) {
                totalCargosClaseBasicoImputacion = totalCargosClaseBasicoImputacion.add(legajoCargoClaseImputacion.getBasico()).setScale(2, RoundingMode.HALF_UP);
                totalCargosClaseAntiguedadImputacion = totalCargosClaseAntiguedadImputacion.add(legajoCargoClaseImputacion.getAntiguedad()).setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal basicoLiquidacion = BigDecimal.ZERO;
            BigDecimal antiguedadLiquidacion = BigDecimal.ZERO;
            if (itemMap.containsKey(1)) {
                basicoLiquidacion = itemMap.get(1).getImporte();
            }
            if (itemMap.containsKey(2)) {
                antiguedadLiquidacion = itemMap.get(2).getImporte();
            }
            BigDecimal totalCodigosRemunerativosImputacion = BigDecimal.ZERO;
            for (um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion legajoCodigoImputacion
                    : imputacionesCodigoRemunerativosPorLegajo.getOrDefault(liquidacion.getLegajoId(), List.of())) {
                if (indiceLiquidacion > 0
                        && !codigoIdRemunerativosSinBasico.contains(legajoCodigoImputacion.getCodigoId())) {
                    continue;
                }
                totalCodigosRemunerativosImputacion = totalCodigosRemunerativosImputacion.add(legajoCodigoImputacion.getImporte()).setScale(2, RoundingMode.HALF_UP);
            }

            // Calcula los items remunerativos liquidados excepto basico y antiguedad
            BigDecimal totalRemunerativosLiquidacion = BigDecimal.ZERO;
            for (um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item item : itemMap.values()) {
                if (codigoIdRemunerativosSinBasico.contains(item.getCodigoId())) {
                    totalRemunerativosLiquidacion = totalRemunerativosLiquidacion.add(item.getImporte()).setScale(2, RoundingMode.HALF_UP);
                }
            }

            BigDecimal totalCodigosNoRemunerativosImputacion = BigDecimal.ZERO;
            for (um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion legajoCodigoImputacion
                    : imputacionesCodigoNoRemunerativosPorLegajo.getOrDefault(liquidacion.getLegajoId(), List.of())) {
                totalCodigosNoRemunerativosImputacion = totalCodigosNoRemunerativosImputacion.add(legajoCodigoImputacion.getImporte()).setScale(2, RoundingMode.HALF_UP);
            }

            // Calcula los items no remunerativos liquidados
            BigDecimal totalNoRemunerativosLiquidacion = BigDecimal.ZERO;
            for (um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item item : itemMap.values()) {
                if (codigoIdNoRemunerativos.contains(item.getCodigoId())) {
                    totalNoRemunerativosLiquidacion = totalNoRemunerativosLiquidacion.add(item.getImporte()).setScale(2, RoundingMode.HALF_UP);
                }
            }

            BigDecimal diferenciaBasico = basicoLiquidacion.subtract(totalCargosBasicoImputacion).subtract(totalCargosClaseBasicoImputacion).setScale(2, RoundingMode.HALF_UP);
            BigDecimal diferenciaAntiguedad = antiguedadLiquidacion.subtract(totalCargosAntiguedadImputacion).subtract(totalCargosClaseAntiguedadImputacion).setScale(2, RoundingMode.HALF_UP);
            BigDecimal diferenciaRemunerativos = totalRemunerativosLiquidacion.subtract(totalCodigosRemunerativosImputacion).setScale(2, RoundingMode.HALF_UP);
            BigDecimal diferenciaNoRemunerativos = totalNoRemunerativosLiquidacion.subtract(totalCodigosNoRemunerativosImputacion).setScale(2, RoundingMode.HALF_UP);

            row = sheet.createRow(++fila);
            this.setCellLong(row, 0, liquidacion.getLegajoId(), style_normal);
            this.setCellString(row, 1, liquidacion.getPersona().getApellidoNombre(), style_normal);
            this.setCellBigDecimal(row, 2, totalCargos, style_normal);
            this.setCellBigDecimal(row, 3, totalCargosBasicoImputacion, style_normal);
            this.setCellBigDecimal(row, 4, totalCargosAntiguedadImputacion, style_normal);
            this.setCellBigDecimal(row, 5, totalCargosClase, style_normal);
            this.setCellBigDecimal(row, 6, totalCargosClaseBasicoImputacion, style_normal);
            this.setCellBigDecimal(row, 7, totalCargosClaseAntiguedadImputacion, style_normal);
            this.setCellBigDecimal(row, 8, basicoLiquidacion, style_normal);
            this.setCellBigDecimal(row, 9, diferenciaBasico, style_normal);
            this.setCellBigDecimal(row, 10, antiguedadLiquidacion, style_normal);
            this.setCellBigDecimal(row, 11, diferenciaAntiguedad, style_normal);
            this.setCellBigDecimal(row, 12, totalCodigosRemunerativosImputacion, style_normal);
            this.setCellBigDecimal(row, 13, totalCodigosNoRemunerativosImputacion, style_normal);
            this.setCellBigDecimal(row, 14, totalRemunerativosLiquidacion, style_normal);
            this.setCellBigDecimal(row, 15, diferenciaRemunerativos, style_normal);
            this.setCellBigDecimal(row, 16, totalNoRemunerativosLiquidacion, style_normal);
            this.setCellBigDecimal(row, 17, diferenciaNoRemunerativos, style_normal);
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
            log.debug("Error generando la planilla {}", e.getMessage());
        }
        return filename;
    }

    private Map<Long, Map<Integer, um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion>> cargarLiquidacionesSemestrePorLegajo(
            List<um.haberes.core.hexagonal.personas.persona.domain.model.Persona> personas, Integer anho,
            int mesDesde, int mesHasta) {
        Set<Long> legajoIdsReporte = new HashSet<>();
        for (um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona : personas) {
            if (persona.getLegajoId() != null) legajoIdsReporte.add(persona.getLegajoId());
        }
        Map<Long, Map<Integer, um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion>> resultado = new HashMap<>();
        for (int mes = mesDesde; mes <= mesHasta; mes++) {
            for (um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion
                    : getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes, 0)) {
                if (liquidacion.getLegajoId() != null && legajoIdsReporte.contains(liquidacion.getLegajoId())) {
                    resultado.computeIfAbsent(liquidacion.getLegajoId(), k -> new HashMap<>())
                            .put(mes, liquidacion);
                }
            }
        }
        return resultado;
    }

    private Map<String, Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item>> cargarItemsSemestrePorLegajoMes(
            List<um.haberes.core.hexagonal.personas.persona.domain.model.Persona> personas,
            Map<Long, Map<Integer, um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion>> liquidacionesPorLegajo,
            Integer anho, int mesDesde, int mesHasta) {
        Map<String, Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item>> resultado = new HashMap<>();
        for (int mes = mesDesde; mes <= mesHasta; mes++) {
            final int mesActual = mes;
            List<Long> legajosMes = personas.stream()
                    .map(um.haberes.core.hexagonal.personas.persona.domain.model.Persona::getLegajoId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .filter(legajoId -> liquidacionesPorLegajo.getOrDefault(legajoId, Map.of()).containsKey(mesActual))
                    .toList();
            if (legajosMes.isEmpty()) continue;
            for (um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item item
                    : getItemsByLegajoIdsAndPeriodoUseCase.getItemsByLegajoIdsAndPeriodo(legajosMes, anho, mes)) {
                resultado.computeIfAbsent(item.getLegajoId() + "." + mes, k -> new HashMap<>())
                        .put(item.getCodigoId(), item);
            }
        }
        return resultado;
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
