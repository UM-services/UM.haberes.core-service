/**
 *
 */
package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.service;

import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetCodigosByTransferibleUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.exception.ImportNewsException;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.exception.PlanillaInvalidaException;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.exception.TituloNotFoundException;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesByCodigosUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.NovedadUploadUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.SaveAllNovedadesUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetAllPersonasUseCase;

import tools.jackson.databind.DeserializationFeature;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import jakarta.transaction.Transactional;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FormulaError;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;

import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadUpload;
import um.haberes.core.util.Periodo;
import um.haberes.core.util.Tool;
import um.haberes.core.util.transfer.ErrorPlanilla;
import um.haberes.core.util.transfer.FileInfo;
import um.haberes.core.util.transfer.NovedadesTransferencia;
import lombok.extern.slf4j.Slf4j;

/**
 * @author daniel
 *
 */
@Service
@Slf4j
public class NovedadFileService {

    private final GetNovedadByUniqueKeyUseCase getNovedadByUniqueKeyUseCase;
    private final SaveAllNovedadesUseCase saveAllNovedadesUseCase;
    private final GetNovedadesByPeriodoUseCase getNovedadesByPeriodoUseCase;
    private final GetNovedadesByCodigosUseCase getNovedadesByCodigosUseCase;
    private final NovedadUploadUseCase novedadUploadUseCase;
    private final GetCodigosByTransferibleUseCase getCodigosByTransferibleUseCase;
    private final GetAllPersonasUseCase getAllPersonasUseCase;

    public NovedadFileService(GetNovedadByUniqueKeyUseCase getNovedadByUniqueKeyUseCase,
                              SaveAllNovedadesUseCase saveAllNovedadesUseCase,
                              GetNovedadesByPeriodoUseCase getNovedadesByPeriodoUseCase,
                              GetNovedadesByCodigosUseCase getNovedadesByCodigosUseCase,
                              NovedadUploadUseCase novedadUploadUseCase,
                              GetCodigosByTransferibleUseCase getCodigosByTransferibleUseCase,
                              GetAllPersonasUseCase getAllPersonasUseCase) {
        this.getNovedadByUniqueKeyUseCase = getNovedadByUniqueKeyUseCase;
        this.saveAllNovedadesUseCase = saveAllNovedadesUseCase;
        this.getNovedadesByPeriodoUseCase = getNovedadesByPeriodoUseCase;
        this.getNovedadesByCodigosUseCase = getNovedadesByCodigosUseCase;
        this.novedadUploadUseCase = novedadUploadUseCase;
        this.getCodigosByTransferibleUseCase = getCodigosByTransferibleUseCase;
        this.getAllPersonasUseCase = getAllPersonasUseCase;
    }

    public String upload(FileInfo fileInfo, Integer anho, Integer mes, Boolean stepByStep) throws TituloNotFoundException {
        List<String> avisos = new ArrayList<>();
        List<ErrorPlanilla> errores = new ArrayList<>();

        var legajoIds = getAllPersonasUseCase.getAllPersonas().stream().collect(Collectors.toMap(persona -> persona.getLegajoId(), persona -> persona));
        List<NovedadUpload> novedades = new ArrayList<>();
        File file = Tool.writeFile(fileInfo);

        // Procesa Excel: valida todas las filas antes de tocar el staging.
        try (InputStream input = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(input)) {
            int sheetCount = workbook.getNumberOfSheets();
            for (int counter = 0; counter < sheetCount; counter++) {
                Sheet sheet = workbook.getSheetAt(counter);
                String sheetName = sheet.getSheetName();
                log.debug("Sheet -> " + sheetName);
                int rows = sheet.getLastRowNum();
                Row header = sheet.getRow(0);

                // Verificacion de encabezados (no bloqueantes: si faltan se omite la hoja)
                String headerLegajo = textoEncabezado(header, 0);
                String headerCodigo = textoEncabezado(header, 1);
                String headerImporte = textoEncabezado(header, 2);
                String headerDependencia = textoEncabezado(header, 3);

                boolean columnLegajoId = "legajoid".equals(headerLegajo);
                boolean columnCodigoId = "codigoid".equals(headerCodigo);
                boolean columnImporte = "importe".equals(headerImporte);
                boolean columnDependenciaId = "dependenciaid".equals(headerDependencia);

                if (!columnLegajoId) {
                    avisos.add("Sheet= " + sheetName + " SIN LegajoId");
                }
                if (!columnCodigoId) {
                    avisos.add("Sheet= " + sheetName + " SIN CodigoId");
                }
                if (columnLegajoId && columnCodigoId && !columnImporte) {
                    avisos.add("Sheet= " + sheetName + " SIN Importe");
                }
                if (!columnLegajoId || !columnCodigoId || !columnImporte) {
                    continue;
                }

                for (int rowNumber = 1; rowNumber <= rows; rowNumber++) {
                    Row row = sheet.getRow(rowNumber);
                    if (row == null) {
                        continue;
                    }
                    int filaExcel = rowNumber + 1;

                    // Legajo: vacío/0 = fila en blanco (se ignora). Un valor no numérico es error.
                    CeldaNumero legajoCell = leerNumero(row, 0);
                    if (legajoCell.esVacia()) {
                        continue;
                    }
                    if (legajoCell.invalida()) {
                        errores.add(new ErrorPlanilla(sheetName, filaExcel, "legajoID", null, null,
                                "legajoID " + legajoCell.motivo()));
                        continue;
                    }
                    if (!esEnteroPositivo(legajoCell.valor())) {
                        if (legajoCell.valor() == 0) {
                            continue;
                        }
                        errores.add(new ErrorPlanilla(sheetName, filaExcel, "legajoID", null, null,
                                "legajoID debe ser un número entero positivo"));
                        continue;
                    }
                    Long legajoId = legajoCell.valor().longValue();

                    CeldaNumero codigoCell = leerNumero(row, 1);
                    if (codigoCell.esVacia()) {
                        errores.add(new ErrorPlanilla(sheetName, filaExcel, "codigoID", legajoId, null,
                                "codigoID vacío"));
                        continue;
                    }
                    if (codigoCell.invalida()) {
                        errores.add(new ErrorPlanilla(sheetName, filaExcel, "codigoID", legajoId, null,
                                "codigoID " + codigoCell.motivo()));
                        continue;
                    }
                    if (!esEnteroPositivo(codigoCell.valor())) {
                        errores.add(new ErrorPlanilla(sheetName, filaExcel, "codigoID", legajoId, null,
                                "codigoID debe ser un número entero positivo"));
                        continue;
                    }
                    Integer codigoId = codigoCell.valor().intValue();

                    CeldaNumero importeCell = leerNumero(row, 2);
                    if (importeCell.esVacia()) {
                        errores.add(new ErrorPlanilla(sheetName, filaExcel, "importe", legajoId, codigoId,
                                "importe vacío"));
                        continue;
                    }
                    if (importeCell.invalida()) {
                        errores.add(new ErrorPlanilla(sheetName, filaExcel, "importe", legajoId, codigoId,
                                "importe " + importeCell.motivo()));
                        continue;
                    }
                    BigDecimal importe = BigDecimal.valueOf(importeCell.valor())
                            .setScale(2, RoundingMode.HALF_UP);

                    Integer dependenciaId = null;
                    if (columnDependenciaId) {
                        CeldaNumero dependenciaCell = leerNumero(row, 3);
                        if (dependenciaCell.invalida()) {
                            errores.add(new ErrorPlanilla(sheetName, filaExcel, "dependenciaID", legajoId,
                                    codigoId, "dependenciaID " + dependenciaCell.motivo()));
                            continue;
                        }
                        if (!dependenciaCell.esVacia()) {
                            if (!esEnteroPositivo(dependenciaCell.valor())) {
                                errores.add(new ErrorPlanilla(sheetName, filaExcel, "dependenciaID", legajoId,
                                        codigoId, "dependenciaID debe ser un número entero positivo"));
                                continue;
                            }
                            dependenciaId = dependenciaCell.valor().intValue();
                        }
                    }

                    if (!legajoIds.containsKey(legajoId)) {
                        avisos.add("Legajo= " + legajoId + " inexistente / Sheet= " + sheetName);
                    } else {
                        novedades.add(new NovedadUpload(null, legajoId, anho, mes, codigoId, dependenciaId,
                                importe, "", (byte) 1, null, null, null));
                    }
                }
            }
        } catch (IOException e) {
            log.debug(e.getMessage());
        }

        if (!errores.isEmpty()) {
            throw new PlanillaInvalidaException(errores);
        }

        try {
            novedadUploadUseCase.reemplazarPendientes(novedades, Boolean.TRUE.equals(stepByStep));
        } catch (Exception e) {
            log.debug(e.getMessage());
            return "Error uploading -> " + e.getMessage();
        }
        return String.join("\n", avisos);
    }

    /**
     * Lee el encabezado de una columna sin asumir el tipo de celda.
     */
    private static String textoEncabezado(Row header, int column) {
        if (header == null) {
            return "";
        }
        Cell cell = header.getCell(column, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) {
            return "";
        }
        String value;
        if (cell.getCellType() == CellType.STRING) {
            value = cell.getStringCellValue();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            value = BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
        } else if (cell.getCellType() == CellType.FORMULA) {
            return "";
        } else {
            return "";
        }
        return value == null ? "" : value.trim().toLowerCase().replace(" ", "");
    }

    /**
     * Resultado de leer una celda como número: valor, vacía o motivo de invalidez.
     */
    private record CeldaNumero(Double valor, String motivo, boolean esVacia) {
        static CeldaNumero valor(double valor) {
            return new CeldaNumero(valor, null, false);
        }

        static CeldaNumero vacia() {
            return new CeldaNumero(null, null, true);
        }

        static CeldaNumero invalida(String motivo) {
            return new CeldaNumero(null, motivo, false);
        }

        boolean invalida() {
            return motivo != null;
        }
    }

    private static CeldaNumero leerNumero(Row row, int column) {
        Cell cell = row.getCell(column, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) {
            return CeldaNumero.vacia();
        }
        CellType type = cell.getCellType();
        if (type == CellType.FORMULA) {
            type = cell.getCachedFormulaResultType();
        }
        return switch (type) {
            case NUMERIC -> CeldaNumero.valor(cell.getNumericCellValue());
            case STRING -> parsearNumero(cell.getStringCellValue());
            case BLANK -> CeldaNumero.vacia();
            case ERROR -> CeldaNumero.invalida("con error de Excel ("
                    + FormulaError.forInt(cell.getErrorCellValue()).getString() + ")");
            case BOOLEAN -> CeldaNumero.invalida("con valor booleano");
            default -> CeldaNumero.invalida("con tipo de celda no soportado");
        };
    }

    private static CeldaNumero parsearNumero(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return CeldaNumero.vacia();
        }
        try {
            double valor = Double.parseDouble(texto.trim().replace(',', '.'));
            if (!Double.isFinite(valor)) {
                return CeldaNumero.invalida("no numérico");
            }
            return CeldaNumero.valor(valor);
        } catch (NumberFormatException e) {
            return CeldaNumero.invalida("no numérico");
        }
    }

    private static boolean esEnteroPositivo(Double valor) {
        return valor != null && valor > 0 && valor == Math.rint(valor);
    }

    @Transactional
    public void importNews(Integer anho, Integer mes) {
        List<Novedad> novedades = new ArrayList<>();
        for (NovedadUpload novedadUpload : novedadUploadUseCase.findAllByPendiente(anho, mes, (byte) 1)) {
            Long novedadId = null;
            try {
                novedadId = getNovedadByUniqueKeyUseCase.getNovedadByUniqueKey(novedadUpload.getLegajoId(), anho, mes,
                        novedadUpload.getCodigoId(), novedadUpload.getDependenciaId())
                        .map(novedad -> novedad.getNovedadId()).orElse(null);
            } catch (IncorrectResultSizeDataAccessException e) {
                throw new ImportNewsException(novedadUpload.getLegajoId(), anho, mes, novedadUpload.getCodigoId(),
                        novedadUpload.getDependenciaId());
            }
            novedades.add(new Novedad(novedadId, novedadUpload.getLegajoId(), anho, mes, novedadUpload.getCodigoId(),
                    novedadUpload.getDependenciaId(), novedadUpload.getImporte(), novedadUpload.getValue(),
                    "Importado Excel", (byte) 1, novedadUpload.getNovedadUploadId(), null, null, null));
        }
        saveAllNovedadesUseCase.saveAllNovedades(novedades);
    }

    /**
     * Copia al período destino las novedades transferibles del mes anterior.
     *
     * <p>El período destino se lee <b>una sola vez</b> y sus claves se resuelven en memoria:
     * antes se hacía un {@code findByUnique} por fila (N + 1 consultas sobre ~2.400 filas) y
     * la transferencia tardaba más de un minuto. Además, al quedar las entidades del destino
     * gestionadas en la misma sesión, el {@code saveAll} sólo emite los UPDATE (batcheados por
     * Hibernate) sin volver a consultar cada fila.</p>
     */
    @Transactional
    public NovedadesTransferencia transfer(Integer anho, Integer mes) {
        Periodo anterior = Periodo.prevMonth(anho, mes);
        List<Integer> codigoIds = getCodigosByTransferibleUseCase.getCodigosByTransferible((byte) 1).stream()
                .map(codigo -> codigo.getCodigoId())
                .toList();
        if (codigoIds.isEmpty()) {
            return new NovedadesTransferencia(0, 0, 0, 0);
        }

        List<Novedad> destino = getNovedadesByPeriodoUseCase.getNovedadesByPeriodo(anho, mes);
        Map<ClaveNovedad, Novedad> existentes = new HashMap<>(destino.size() * 2);
        for (Novedad novedad : destino) {
            existentes.putIfAbsent(ClaveNovedad.of(novedad), novedad);
        }
        if (existentes.size() != destino.size()) {
            log.warn("Transferencia {}/{}: el período destino tiene {} claves duplicadas",
                    mes, anho, destino.size() - existentes.size());
        }

        List<Novedad> origen = getNovedadesByCodigosUseCase.getNovedadesByCodigos(codigoIds, anterior.getAnho(), anterior.getMes());
        List<Novedad> novedades = new ArrayList<>(origen.size());
        Set<ClaveNovedad> procesadas = new HashSet<>(origen.size() * 2);
        int nuevas = 0;
        int actualizadas = 0;
        int sinCambios = 0;
        int repetidas = 0;
        for (Novedad old : origen) {
            ClaveNovedad clave = ClaveNovedad.of(old);
            // El único de `novedad` permite varias filas con dependencia NULL: se copia una sola
            // para no duplicar en el destino (el legacy hubiera insertado todas).
            if (!procesadas.add(clave)) {
                repetidas++;
                continue;
            }
            Novedad existente = existentes.get(clave);
            if (existente == null) {
                nuevas++;
            } else if (sinCambios(existente, old)) {
                // Reejecutar la transferencia no debe reescribir filas idénticas: sin UPDATE ni
                // evento de auditoría por fila. En MySQL un UPDATE cuesta un viaje por fila.
                sinCambios++;
                continue;
            } else {
                actualizadas++;
            }
            novedades.add(
                    new Novedad(existente == null ? null : existente.getNovedadId(), old.getLegajoId(), anho, mes,
                            old.getCodigoId(), old.getDependenciaId(), old.getImporte(), old.getValue(),
                            "Transferido", (byte) 1, null, null, null, null));
        }
        if (repetidas > 0) {
            log.warn("Transferencia {}/{}: {} claves repetidas en el período de origen omitidas", mes, anho, repetidas);
        }

        if (!novedades.isEmpty()) {
            saveAllNovedadesUseCase.saveAllNovedades(novedades);
        }
        log.info("Transferencia {}/{}: {} novedades ({} nuevas, {} actualizadas, {} sin cambios)", mes, anho,
                origen.size() - repetidas, nuevas, actualizadas, sinCambios);
        return new NovedadesTransferencia(nuevas, actualizadas, sinCambios, origen.size() - repetidas);
    }

    /** ¿El destino ya tiene exactamente lo que la transferencia escribiría? */
    private static boolean sinCambios(Novedad destino, Novedad origen) {
        return "Transferido".equals(destino.getObservaciones())
                && Byte.valueOf((byte) 1).equals(destino.getImportado())
                && destino.getNovedadUploadId() == null
                && mismoImporte(destino.getImporte(), origen.getImporte())
                && texto(destino.getValue()).equals(texto(origen.getValue()));
    }

    private static boolean mismoImporte(BigDecimal destino, BigDecimal origen) {
        if (destino == null || origen == null) {
            return destino == origen;
        }
        return destino.compareTo(origen) == 0;
    }

    private static String texto(String value) {
        return value == null ? "" : value;
    }

    /** Clave única lógica de una novedad: legajo + código + dependencia (período aparte). */
    private record ClaveNovedad(Long legajoId, Integer codigoId, Integer dependenciaId) {

        static ClaveNovedad of(Novedad novedad) {
            return new ClaveNovedad(novedad.getLegajoId(), novedad.getCodigoId(), novedad.getDependenciaId());
        }
    }

}
