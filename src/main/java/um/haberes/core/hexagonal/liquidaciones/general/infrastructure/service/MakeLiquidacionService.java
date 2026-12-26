package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.LiquidacionState;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.CreateActividadUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.GetActividadByUniqueUseCase;
import um.haberes.core.hexagonal.etec.arraigo_escala.domain.ports.in.GetEscalaArraigoEtecUseCase;
import um.haberes.core.hexagonal.etec.asignacion_cargo.domain.ports.in.GetEtecAsignacionCargoUseCase;
import um.haberes.core.hexagonal.etec.control_etec.domain.ports.in.GetControlEtecUseCase;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.in.GetEscalaHoraEtecUseCase;
import um.haberes.core.hexagonal.etec.liquidacion.domain.ports.in.EtecLiquidacionCalculatorUseCase;
import um.haberes.core.hexagonal.etec.presentismo.domain.ports.in.GetEtecPresentismoUseCase;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.in.GetEtecPresentismoHorasUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargosActivosByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasByCategoriaIdsUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByLegajoUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByLegajoWithAdicionalUseCase;
import um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.ports.in.GetAllCursoDesarraigosByLegajoUseCase;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.ports.in.GetCursoFusionsByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetAllCodigosUseCase;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.in.DesignacionToolUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.DeleteItemsByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.SaveAllItemsUseCase;
import um.haberes.core.hexagonal.liquidaciones.letra.domain.ports.in.DeleteLetraByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.letra.domain.ports.in.GetLetraByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.letra.domain.ports.in.CreateLetraUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.CreateLiquidacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.DeleteLiquidacionByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByPeriodoAnteriorUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.DeleteNovedadUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesByLegajoAndCodigoUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesDuplicadasUseCase;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.in.GenerarArchivoSijpUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetAllDependenciasUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciasByIdsUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.UpdatePersonaUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.CalculateAntiguedadUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.GetAdicionalCursoTablaUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.GetLiquidacionAdicionalUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.ManageLiquidacionAdicionalUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetAntiguedadByUniqueUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseDetalleUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriaPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in.GetCodigoGrupoUseCase;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.proceso.domain.ports.in.EjecutarLiquidacionLegacyUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.LegajoControlQueryUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.ManageLegajoControlUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GenerarCargosLegajoUseCase;
import um.haberes.core.util.Periodo;
import um.haberes.core.util.Tool;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author daniel
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MakeLiquidacionService implements EjecutarLiquidacionLegacyUseCase {

    // region Constantes de Códigos de Liquidación
    private static final int CODIGO_BASICO = 1;
    private static final int CODIGO_ANTIGUEDAD = 2;
    private static final int CODIGO_AGUINALDO = 3;
    private static final int CODIGO_ESTADO_DOCENTE = 4;
    private static final int CODIGO_INCENTIVO_POSGRADO = 9;
    private static final int CODIGO_PRESENTISMO = 16;
    private static final int CODIGO_DESCUENTO_PRESENTISMO = 17;
    private static final int CODIGO_INASISTENCIAS = 18;
    private static final int CODIGO_HORAS_EXTRAS = 19;
    private static final int CODIGO_DESARRAIGO = 21;
    private static final int CODIGO_AGUINALDO_ETEC = 29;
    private static final int CODIGO_LICENCIA_MATERNIDAD = 30;
    private static final int CODIGO_ADICIONAL_CARGO_CLASE = 38;
    private static final int CODIGO_AJUSTE_FAVOR_EMPLEADO = 45;
    private static final int CODIGO_VACACIONES = 57;
    private static final int CODIGO_JUBILACION = 61;
    private static final int CODIGO_INSSJP = 62;
    private static final int CODIGO_OBRA_SOCIAL = 63;
    private static final int CODIGO_JUBILACION_SECUNDARIO = 70;
    private static final int CODIGO_AJUSTE_FAVOR_EMPRESA = 75;
    private static final int CODIGO_TOTAL_REMUNERATIVO = 96;
    private static final int CODIGO_TOTAL_NO_REMUNERATIVO = 97;
    private static final int CODIGO_TOTAL_DEDUCCIONES = 98;
    private static final int CODIGO_NETO = 99;
    private static final int CODIGO_NOVEDAD_AJUSTE_BASICO = 980;
    // endregion

    private final int constLiquidarConFusion = 1;
    private final int constLiquidarSinFusion = 2;

    private final GetCargoLiquidacionesByLegajoUseCase getCargoLiquidacionesByLegajoUseCase;
    private final GetCargosActivosByLegajoUseCase getCargosActivosByLegajoUseCase;
    private final DesignacionToolUseCase designacionToolUseCase;
    private final CargoClaseDetalleUseCase cargoClaseDetalleService;
    private final GetControlByPeriodoUseCase controlService;
    private final GetPersonaByLegajoUseCase getPersonaByLegajoUseCase;
    private final UpdatePersonaUseCase updatePersonaUseCase;
    private final GetNovedadesByLegajoUseCase getNovedadesByLegajoUseCase;
    private final GetNovedadesByLegajoAndCodigoUseCase getNovedadesByLegajoAndCodigoUseCase;
    private final DeleteNovedadUseCase deleteNovedadUseCase;
    private final DeleteItemsByLegajoUseCase deleteItemsByLegajoUseCase;
    private final SaveAllItemsUseCase saveAllItemsUseCase;
    private final LegajoControlQueryUseCase legajoControlQueryUseCase;
    private final ManageLegajoControlUseCase manageLegajoControlUseCase;
    private final GetCodigoGrupoUseCase codigoGrupoService;
    private final GetAllCursoDesarraigosByLegajoUseCase getAllCursoDesarraigosByLegajoUseCase;
    private final GetCursoFusionsByLegajoUseCase getCursoFusionsByLegajoUseCase;
    private final GetAllDependenciasUseCase getAllDependenciasUseCase;
    private final GetDependenciasByIdsUseCase getDependenciasByIdsUseCase;
    private final GetCategoriasByCategoriaIdsUseCase getCategoriasByCategoriaIdsUseCase;
    private final CalculateAntiguedadUseCase calculateAntiguedadUseCase;
    private final GetAntiguedadByUniqueUseCase getAntiguedadByUniqueUseCase;
    private final GetLiquidacionByUniqueKeyUseCase getLiquidacionByUniqueKeyUseCase;
    private final GetLiquidacionByPeriodoAnteriorUseCase getLiquidacionByPeriodoAnteriorUseCase;
    private final CreateLiquidacionUseCase createLiquidacionUseCase;
    private final DeleteLiquidacionByLegajoUseCase deleteLiquidacionByLegajoUseCase;
    private final GetActividadByUniqueUseCase getActividadByUniqueUseCase;
    private final CreateActividadUseCase createActividadUseCase;
    private final GetLetraByUniqueKeyUseCase getLetraByUniqueKeyUseCase;
    private final CreateLetraUseCase createLetraUseCase;
    private final DeleteLetraByUniqueKeyUseCase deleteLetraByUniqueKeyUseCase;
    private final GetNovedadesDuplicadasUseCase getNovedadesDuplicadasUseCase;
    private final GetAllCursoCargosByLegajoUseCase getAllCursoCargosByLegajoUseCase;
    private final GetAllCursoCargosByLegajoWithAdicionalUseCase getAllCursoCargosByLegajoWithAdicionalUseCase;
    private final GetAllCodigosUseCase getAllCodigosUseCase;
    private final GetAdicionalCursoTablaUseCase adicionalCursoTablaService;
    private final GetCategoriaPeriodoUseCase categoriaPeriodoService;
    private final GetLiquidacionAdicionalUseCase liquidacionAdicionalService;
    private final ManageLiquidacionAdicionalUseCase manageLiquidacionAdicionalUseCase;
    private final GenerarCargosLegajoUseCase generarCargosLegajoUseCase;
    private final GetControlEtecUseCase getControlEtecUseCase;
    private final GetEtecAsignacionCargoUseCase getEtecAsignacionCargoUseCase;
    private final GetEscalaArraigoEtecUseCase getEscalaArraigoEtecUseCase;
    private final GetEscalaHoraEtecUseCase getEscalaHoraEtecUseCase;
    private final EtecLiquidacionCalculatorUseCase etecLiquidacionCalculatorUseCase;
    private final GetEtecPresentismoUseCase getEtecPresentismoUseCase;
    private final GetEtecPresentismoHorasUseCase getEtecPresentismoHorasUseCase;
    private final GenerarArchivoSijpUseCase generarArchivoSijpUseCase;
    private final Environment environment;

    @Transactional
    public LiquidacionState makeContext(Long legajoId, Integer anho, Integer mes) {
        this.deleteNovedadDuplicada(anho, mes);
        LiquidacionState state = new LiquidacionState();
        state.setIndices(designacionToolUseCase.indiceAntiguedad(legajoId, anho, mes));
        state.setPersona(getPersonaByLegajoUseCase.getPersonaByLegajo(legajoId).orElseThrow());
        state.setControl(controlService.findByPeriodo(anho, mes));
        if (legajoControlQueryUseCase.findOptionalByUnique(legajoId, anho, mes).isEmpty()) {
            manageLegajoControlUseCase.add(um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl.builder().legajoId(legajoId).anho(anho).mes(mes)
                    .liquidado((byte) 0).fusionado((byte) 0).bonoEnviado((byte) 0).build());
        }
        state.setCodigos(getAllCodigosUseCase.getAllCodigos().stream().collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo::getCodigoId, codigo -> codigo)));
        state.setControlEtec(getControlEtecUseCase.findByPeriodo(anho, mes).orElse(null));
        Set<Integer> etecCategoriasSinPresentismo = new HashSet<>(
                getEtecPresentismoUseCase.getCategoriasSinPresentismo(legajoId, anho, mes));
        if (getEtecPresentismoHorasUseCase.existe(legajoId, anho, mes)) {
            getEscalaHoraEtecUseCase.findByPeriodo(anho, mes).stream()
                    .map(um.haberes.core.hexagonal.etec.hora_escala.domain.model.EscalaHoraEtec::getCategoriaId)
                    .filter(Objects::nonNull)
                    .forEach(etecCategoriasSinPresentismo::add);
        }
        state.setEtecCategoriasSinPresentismo(etecCategoriasSinPresentismo);
        state.setNovedades(getNovedadesByLegajoUseCase.getNovedadesByLegajo(legajoId, anho, mes).stream().filter(novedad -> !Objects.equals(novedad.getCodigoId(), CODIGO_NOVEDAD_AJUSTE_BASICO)).collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad::getCodigoId, novedad -> novedad)));
        return state;
    }

    @Transactional
    public List<um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> basicoAndAntiguedad(Long legajoId, Integer anho, Integer mes) {
        LiquidacionState state = makeContext(legajoId, anho, mes);
        calculaBasicoAndAntiguedad(legajoId, anho, mes, state);
        return new ArrayList<>(state.getItems().values());
    }

    public void liquidacionByLegajoId(Long legajoId, Integer anho, Integer mes, Boolean force) {
        LiquidacionState state = new LiquidacionState();
        if (!puedeLiquidar(legajoId, anho, mes, force, state)) {
            return;
        }

        inicializarLiquidacion(legajoId, anho, mes, state);

        List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> allCodigoGrupos = codigoGrupoService.findAll();
        List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> remunerativosGrupos = allCodigoGrupos.stream().filter(c -> c.getRemunerativo() == 1).toList();
        List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> noRemunerativosGrupos = allCodigoGrupos.stream().filter(c -> c.getNoRemunerativo() == 1).toList();
        List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> deduccionGrupos = allCodigoGrupos.stream().filter(c -> c.getDeduccion() == 1).toList();

        if (!esPeriodoLiquidable(legajoId, anho, mes, state)) {
            return;
        }

        BigDecimal coeficienteLiquidacion = (mes == 6 || mes == 12) ? new BigDecimal("1.5") : BigDecimal.ONE;

        // --- Start Calculation Flow ---
        calculaBasicoAndAntiguedad(legajoId, anho, mes, state);
        calcularConceptosEtec(legajoId, anho, mes, state);
        calcularConceptosGenerales(legajoId, anho, mes, remunerativosGrupos, noRemunerativosGrupos, state);
        calcularTotalesParciales(legajoId, anho, mes, remunerativosGrupos, noRemunerativosGrupos, state);
        calcularDescuentosPorAusencia(legajoId, anho, mes, state);
        recalcularTotales(legajoId, anho, mes, remunerativosGrupos, noRemunerativosGrupos, state);
        calcularAportes(legajoId, anho, mes, coeficienteLiquidacion, state);
        calcularDeducciones(legajoId, anho, mes, deduccionGrupos, state);
        aplicarAjusteNeto(legajoId, anho, mes, state);
        calcularNetoFinal(legajoId, anho, mes, state);
        // --- End Calculation Flow ---

        persistirResultadosLiquidacion(legajoId, anho, mes, state);
    }

    private boolean puedeLiquidar(Long legajoId, Integer anho, Integer mes, Boolean force, LiquidacionState state) {
        if (!force) {
            var liquidacion = getLiquidacionByUniqueKeyUseCase.getLiquidacionByUniqueKey(legajoId, anho, mes);
            if (liquidacion.isPresent() && liquidacion.get().getBloqueado() == (byte) 1) {
                return false;
            }
        }

        state.setPersona(getPersonaByLegajoUseCase.getPersonaByLegajo(legajoId).orElseThrow());
        if (state.getPersona().getEstado() == 9 && "N".equals(state.getPersona().getLiquida())) {
            var liquidacionAnterior = getLiquidacionByPeriodoAnteriorUseCase
                    .getLiquidacionByPeriodoAnterior(legajoId, anho, mes);
            if (liquidacionAnterior.isPresent() && liquidacionAnterior.get().getEstado() == 1
                    && "S".equals(liquidacionAnterior.get().getLiquida())) {
                log.debug("SIN LiquidacionEntity {}/{}/{}", legajoId, anho, mes);
                return false;
            }
            if (liquidacionAnterior.isEmpty()) {
                log.debug("No previous liquidation found, proceeding.");
            }
        }

        if (!(state.getPersona().getEstado() == 1 && "S".equals(state.getPersona().getLiquida()))) {
            var liquidacionAnterior = getLiquidacionByPeriodoAnteriorUseCase
                    .getLiquidacionByPeriodoAnterior(legajoId, anho, mes);
            if (liquidacionAnterior.isPresent() && liquidacionAnterior.get().getEstado() == 9
                    && "S".equals(liquidacionAnterior.get().getLiquida())) {
                state.getPersona().setLiquida("N");
                updatePersonaUseCase.updatePersona(legajoId, state.getPersona()).orElseThrow();
                return false;
            }
            if (liquidacionAnterior.isEmpty()) {
                log.debug("No previous liquidation found, proceeding.");
            }
        }
        return true;
    }

    private void inicializarLiquidacion(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        LiquidacionState freshState = makeContext(legajoId, anho, mes);
        state.copiarContexto(freshState);

        calculateAntiguedadUseCase.calculate(legajoId, anho, mes);
        cargarPorcentajeArraigo(legajoId, anho, mes, state);
        validarCatalogoEtec(legajoId, anho, mes, state);
        manageLiquidacionAdicionalUseCase.deleteAllByLegajo(legajoId, anho, mes);
        deleteItemsByLegajoUseCase.deleteItemsByLegajo(legajoId, anho, mes);
        deleteLiquidacionByLegajoUseCase.deleteLiquidacionByLegajo(legajoId, anho, mes);
    }

    /**
     * Resuelve el porcentaje de arraigo ETEC según la antigüedad ETEC del legajo. Se ejecuta
     * después de {@code antiguedadService.calculate}, así que el registro del período está al día.
     * Sin antigüedad ETEC, o con menos de dos años, el porcentaje queda en cero.
     */
    private void cargarPorcentajeArraigo(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        int anios = getAntiguedadByUniqueUseCase.findOptional(legajoId, anho, mes)
                .map(antiguedad -> Math.max(0, antiguedad.getMesesEtec() / 12))
                .orElse(0);
        state.setPorcentajeArraigoEtec(getEscalaArraigoEtecUseCase.porcentajeParaAnios(anios));
    }

    private boolean esPeriodoLiquidable(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        boolean tieneNovedadesEspeciales = state.getNovedades().containsKey(CODIGO_AGUINALDO) || state.getNovedades().containsKey(CODIGO_AGUINALDO_ETEC) || state.getNovedades().containsKey(CODIGO_VACACIONES);
        if (tieneNovedadesEspeciales) {
            return true;
        }
        boolean tieneCargosActivos = !getCargosActivosByLegajoUseCase.getCargosActivosByLegajo(legajoId, anho, mes).isEmpty();
        boolean tieneCargosClase = !cargoClaseDetalleService.findAllByLegajo(legajoId, anho, mes).isEmpty();
        return tieneCargosActivos || tieneCargosClase;
    }

    private void calcularConceptosGenerales(Long legajoId, Integer anho, Integer mes, List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> remunerativos, List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> noRemunerativos, LiquidacionState state) {
        // Incentivo Posgrado
        BigDecimal incentivoPosgrado = switch (state.getPersona().getPosgrado()) {
            case 1 -> state.getControl().getDoctorado();
            case 2 -> state.getControl().getMaestria();
            case 3 -> state.getControl().getEspecializacion();
            default -> BigDecimal.ZERO;
        };
        if (incentivoPosgrado.compareTo(BigDecimal.ZERO) > 0) {
            addItem(legajoId, anho, mes, CODIGO_INCENTIVO_POSGRADO, incentivoPosgrado, state);
        }

        // Carga de Novedades Remunerativas
        for (um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo codigoGrupo : remunerativos) {
            if (state.getNovedades().containsKey(codigoGrupo.getCodigoId())) {
                addItem(legajoId, anho, mes, codigoGrupo.getCodigoId(), state.getNovedades().get(codigoGrupo.getCodigoId()).getImporte(), state);
            }
        }

        // Desarraigo
        BigDecimal totalDesarraigo = getAllCursoDesarraigosByLegajoUseCase.getAllCursoDesarraigosByLegajo(legajoId, anho, mes)
                .stream()
                .map(um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.model.CursoDesarraigo::getImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalDesarraigo.compareTo(BigDecimal.ZERO) != 0) {
            addItem(legajoId, anho, mes, CODIGO_DESARRAIGO, totalDesarraigo, state);
        }

        // Cargos con clase
        calcularCargosConClase(legajoId, anho, mes, state);

        // Carga de Novedades No Remunerativas
        for (um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo codigoGrupo : noRemunerativos) {
            if (state.getNovedades().containsKey(codigoGrupo.getCodigoId())) {
                addItem(legajoId, anho, mes, codigoGrupo.getCodigoId(), state.getNovedades().get(codigoGrupo.getCodigoId()).getImporte(), state);
            }
        }
    }

    private void calcularCargosConClase(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        log.debug("Processing MakeLiquidacionService.calcularCargosConClase");

        state.setCargoClases(cargoClaseDetalleService.findAllByLegajo(legajoId, anho, mes));

        for (um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle detalle : state.getCargoClases()) {
            log.debug("CargoClaseDetalle -> {}", detalle);
            BigDecimal basico = detalle.getValorHora().multiply(new BigDecimal(detalle.getHoras())).setScale(2, RoundingMode.HALF_UP);
            addItem(legajoId, anho, mes, CODIGO_BASICO, basico, state);

            BigDecimal antiguedad = basico.multiply(state.getIndices().getFirst()).setScale(2, RoundingMode.HALF_UP);
            addItem(legajoId, anho, mes, CODIGO_ANTIGUEDAD, antiguedad, state);

            // Cálculo Adicional
            if (detalle.getAplicaAdicional() == 1) {
                var adicionalHora = state.getControl().getAdicionalHoraCargoClase();
                if (adicionalHora.compareTo(BigDecimal.ZERO) != 0) {
                    BigDecimal adicional = adicionalHora.multiply(new BigDecimal(detalle.getHoras())).setScale(2, RoundingMode.HALF_UP);
                    addItem(legajoId, anho, mes, CODIGO_ADICIONAL_CARGO_CLASE, adicional, state);
                }
            }
        }

    }

    private void calcularTotalesParciales(Long legajoId, Integer anho, Integer mes, List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> remunerativos, List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> noRemunerativos, LiquidacionState state) {
        // Total Remunerativo Parcial
        BigDecimal totalRemunerativo = sumarItemsPorGrupo(remunerativos, Set.of(CODIGO_INASISTENCIAS), state);
        setItem(legajoId, anho, mes, CODIGO_TOTAL_REMUNERATIVO, totalRemunerativo, state);

        // Total No Remunerativo Parcial
        BigDecimal totalNoRemunerativo = sumarItemsPorGrupo(noRemunerativos, Collections.emptySet(), state);
        setItem(legajoId, anho, mes, CODIGO_TOTAL_NO_REMUNERATIVO, totalNoRemunerativo, state);
    }

    private void calcularDescuentosPorAusencia(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        log.debug("\n\n\nProcessing MakeLiquidacionService.calcularDescuentosPorAusencia\n\n\n");
        BigDecimal aguinaldo = getItemValue(CODIGO_AGUINALDO, state);
        BigDecimal totalRemunerativo = getItemValue(CODIGO_TOTAL_REMUNERATIVO, state);
        log.debug("Total Remunerativo = {}", totalRemunerativo);
        BigDecimal valorMes = totalRemunerativo.subtract(aguinaldo).setScale(2, RoundingMode.HALF_UP);
        log.debug("Valor Mes = {}", valorMes);
        BigDecimal valorDia = valorMes.divide(new BigDecimal(30), 5, RoundingMode.HALF_UP);
        log.debug("Valor Dia = {}", valorDia);

        // Inasistencias
        if (state.getNovedades().containsKey(CODIGO_INASISTENCIAS)) {
            int diasInasistencia = state.getNovedades().get(CODIGO_INASISTENCIAS).getImporte().intValue();
            BigDecimal inasistencias = new BigDecimal(-1).multiply(new BigDecimal(diasInasistencia).multiply(valorDia)).setScale(2, RoundingMode.HALF_UP);
            log.debug("Inasistencias = {}", inasistencias);
            setItem(legajoId, anho, mes, CODIGO_INASISTENCIAS, inasistencias, state);
        }

        // Licencia por Maternidad
        if (state.getNovedades().containsKey(CODIGO_LICENCIA_MATERNIDAD)) {
            int diasLicencia = state.getNovedades().get(CODIGO_LICENCIA_MATERNIDAD).getImporte().intValue();
            if (state.getPersona().getEstado() == 4 && diasLicencia > 0) {
                BigDecimal licenciaMaternidad = new BigDecimal(-1).multiply(new BigDecimal(diasLicencia).multiply(valorDia)).setScale(2, RoundingMode.HALF_UP);
                addItem(legajoId, anho, mes, CODIGO_LICENCIA_MATERNIDAD, licenciaMaternidad, state);
            }
        }
    }

    private void recalcularTotales(Long legajoId, Integer anho, Integer mes, List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> remunerativos, List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> noRemunerativos, LiquidacionState state) {
        // Recalcular Total Remunerativo
        BigDecimal totalRemunerativo = sumarItemsPorGrupo(remunerativos, Collections.emptySet(), state);
        setItem(legajoId, anho, mes, CODIGO_TOTAL_REMUNERATIVO, totalRemunerativo, state);

        // Recalcular Total No Remunerativo
        BigDecimal totalNoRemunerativo = sumarItemsPorGrupo(noRemunerativos, Collections.emptySet(), state);
        setItem(legajoId, anho, mes, CODIGO_TOTAL_NO_REMUNERATIVO, totalNoRemunerativo, state);
    }

    private void calcularAportes(Long legajoId, Integer anho, Integer mes, BigDecimal coeficienteLiquidacion, LiquidacionState state) {
        log.debug("\n\n\nProcessing MakeLiquidacionService.calcularAportes\n\n\n");
        BigDecimal conAportes = getItemValue(CODIGO_TOTAL_REMUNERATIVO, state);

        // Jubilación
        BigDecimal jubilacion;
        BigDecimal coeficienteJubilacion = state.getControl().getJubilaem().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
        log.debug("Calculo Jubilacion . . .");
        log.debug("Coeficiente Jubilacion = {}", coeficienteJubilacion);
        if (conAportes.compareTo(coeficienteLiquidacion.multiply(state.getControl().getMaximo1sijp())) <= 0) {
            jubilacion = conAportes.multiply(coeficienteJubilacion).setScale(2, RoundingMode.HALF_UP);
        } else {
            jubilacion = coeficienteLiquidacion.multiply(coeficienteJubilacion).multiply(state.getControl().getMaximo1sijp()).setScale(2, RoundingMode.HALF_UP);
        }
        log.debug("Jubilacion = {}", jubilacion);
        if (jubilacion.compareTo(BigDecimal.ZERO) != 0) {
            addItem(legajoId, anho, mes, CODIGO_JUBILACION, jubilacion, state);
        }

        // Jubilación Secundario (ETEC)
        if (evaluarJubilacionSecundaria(legajoId, anho, mes, state)) {
            BigDecimal jubilacionEtec = conAportes.multiply(new BigDecimal("0.02")).setScale(2, RoundingMode.HALF_UP);
            if (jubilacionEtec.compareTo(BigDecimal.ZERO) != 0) {
                addItem(legajoId, anho, mes, CODIGO_JUBILACION_SECUNDARIO, jubilacionEtec, state);
            }
        }

        // INSSJP
        BigDecimal inssjp;
        BigDecimal coeficienteInssjp = state.getControl().getInssjpem().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
        if (conAportes.compareTo(coeficienteLiquidacion.multiply(state.getControl().getMaximo5sijp())) <= 0) {
            inssjp = conAportes.multiply(coeficienteInssjp).setScale(2, RoundingMode.HALF_UP);
        } else {
            inssjp = coeficienteLiquidacion.multiply(coeficienteInssjp).multiply(state.getControl().getMaximo5sijp()).setScale(2, RoundingMode.HALF_UP);
        }
        if (state.getPersona().getEstadoAfip() == 2) {
            inssjp = BigDecimal.ZERO;
        }
        if (inssjp.compareTo(BigDecimal.ZERO) != 0) {
            addItem(legajoId, anho, mes, CODIGO_INSSJP, inssjp, state);
        }

        // Obra Social
        log.debug("Calculo Obra Social . . .");
        BigDecimal obraSocial = inssjp;
        log.debug("Obra Social = {}", obraSocial);
        if (state.getPersona().getEstadoAfip() == 2 || conAportes.compareTo(BigDecimal.ZERO) == 0) {
            obraSocial = BigDecimal.ZERO;
        }
        if (obraSocial.compareTo(BigDecimal.ZERO) != 0) {
            log.debug("Registrando Obra Social . . .");
            addItem(legajoId, anho, mes, CODIGO_OBRA_SOCIAL, obraSocial, state);
        }
    }

    private void calcularDeducciones(Long legajoId, Integer anho, Integer mes, List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> deduccionGrupos, LiquidacionState state) {
        // Cargar Novedades de Deducción
        for (um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo codigoGrupo : deduccionGrupos) {
            if (state.getNovedades().containsKey(codigoGrupo.getCodigoId())) {
                BigDecimal value = state.getNovedades().get(codigoGrupo.getCodigoId()).getImporte();
                if (value.compareTo(BigDecimal.ZERO) != 0) {
                    addItem(legajoId, anho, mes, codigoGrupo.getCodigoId(), value, state);
                }
            }
        }

        // Calcular Total Deducciones
        BigDecimal totalDeducciones = sumarItemsPorGrupo(deduccionGrupos, Collections.emptySet(), state);
        setItem(legajoId, anho, mes, CODIGO_TOTAL_DEDUCCIONES, totalDeducciones, state);
    }

    private void aplicarAjusteNeto(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        BigDecimal rem = getItemValue(CODIGO_TOTAL_REMUNERATIVO, state);
        BigDecimal noRem = getItemValue(CODIGO_TOTAL_NO_REMUNERATIVO, state);
        BigDecimal ded = getItemValue(CODIGO_TOTAL_DEDUCCIONES, state);
        BigDecimal neto = rem.add(noRem).subtract(ded);
        BigDecimal centavos = neto.subtract(neto.setScale(0, RoundingMode.HALF_UP));

        if (centavos.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal value = centavos.abs();
            addItem(legajoId, anho, mes, CODIGO_AJUSTE_FAVOR_EMPRESA, value, state);
            addItem(legajoId, anho, mes, CODIGO_TOTAL_DEDUCCIONES, value, state);
        }
        if (centavos.compareTo(BigDecimal.ZERO) < 0) {
            BigDecimal value = centavos.abs();
            addItem(legajoId, anho, mes, CODIGO_AJUSTE_FAVOR_EMPLEADO, value, state);
            addItem(legajoId, anho, mes, CODIGO_TOTAL_NO_REMUNERATIVO, value, state);
        }
    }

    private void calcularNetoFinal(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        BigDecimal rem = getItemValue(CODIGO_TOTAL_REMUNERATIVO, state);
        BigDecimal noRem = getItemValue(CODIGO_TOTAL_NO_REMUNERATIVO, state);
        BigDecimal ded = getItemValue(CODIGO_TOTAL_DEDUCCIONES, state);
        BigDecimal neto = rem.add(noRem).subtract(ded);
        setItem(legajoId, anho, mes, CODIGO_NETO, neto, state);
    }

    private void persistirResultadosLiquidacion(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        saveAllItemsUseCase.saveAllItems(new ArrayList<>(state.getItems().values()));

        um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion = um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion.builder()
                .legajoId(legajoId)
                .anho(anho)
                .mes(mes)
                .fechaLiquidacion(Tool.dateAbsoluteArgentina())
                .dependenciaId(state.getPersona().getDependenciaId())
                .salida(state.getPersona().getSalida())
                .totalRemunerativo(getItemValue(CODIGO_TOTAL_REMUNERATIVO, state))
                .totalNoRemunerativo(getItemValue(CODIGO_TOTAL_NO_REMUNERATIVO, state))
                .totalDeduccion(getItemValue(CODIGO_TOTAL_DEDUCCIONES, state))
                .totalNeto(getItemValue(CODIGO_NETO, state))
                .bloqueado((byte) 0)
                .estado(state.getPersona().getEstado())
                .liquida(state.getPersona().getLiquida())
                .build();
        createLiquidacionUseCase.createLiquidacion(liquidacion);

        if (getActividadByUniqueUseCase.findOptional(legajoId, anho, mes).isEmpty()) {
            createActividadUseCase.add(um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad.builder().legajoId(legajoId).anho(anho).mes(mes)
                    .docente((byte) 1).otras((byte) 1).clases((byte) 1).dependenciaId(10).build());
        }

        if (getLetraByUniqueKeyUseCase.getLetraByUniqueKey(legajoId, anho, mes).isEmpty()) {
            createLetraUseCase.createLetra(new um.haberes.core.hexagonal.liquidaciones.letra.domain.model.Letra(null, legajoId, anho, mes, BigDecimal.ZERO, ""));
        }

        um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl legajoControl = legajoControlQueryUseCase.findByUnique(legajoId, anho, mes);
        legajoControl.setLiquidado((byte) 1);
        manageLegajoControlUseCase.update(legajoControl, legajoControl.getLegajoControlId());
    }

    @Transactional
    public void deleteLiquidacionByLegajoId(Long legajoId, Integer anho, Integer mes, Boolean force) {
        if (!force) {
            var liquidacion = getLiquidacionByUniqueKeyUseCase.getLiquidacionByUniqueKey(legajoId, anho, mes);
            if (liquidacion.isPresent() && liquidacion.get().getBloqueado() == (byte) 1) {
                return;
            }
            if (liquidacion.isEmpty()) log.debug("Nothing to do");
        }

        manageLiquidacionAdicionalUseCase.deleteAllByLegajo(legajoId, anho, mes);
        deleteLetraByUniqueKeyUseCase.deleteLetraByUniqueKey(legajoId, anho, mes);
        deleteItemsByLegajoUseCase.deleteItemsByLegajo(legajoId, anho, mes);
        deleteLiquidacionByLegajoUseCase.deleteLiquidacionByLegajo(legajoId, anho, mes);
        um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl legajoControl = legajoControlQueryUseCase.findByUnique(legajoId, anho, mes);
        legajoControl.setLiquidado((byte) 0);
        manageLegajoControlUseCase.update(legajoControl, legajoControl.getLegajoControlId());
    }

    public void calculaBasicoAndAntiguedad(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        Map<String, um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia> dependenciasBySede = getAllDependenciasUseCase.getAllDependencias().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia::getSedeKey, Function.identity(), (d1, d2) -> d1));

        Map<Integer, Integer> horasDependencia = new HashMap<>();
        List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursosCargoConAdicional = getAllCursoCargosByLegajoWithAdicionalUseCase.getAllCursoCargosByLegajoWithAdicional(legajoId, anho, mes);
        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursosCargoConAdicional) {
            var curso = cursoCargo.getCurso();
            if (curso == null) continue;
            String sedeKey = curso.getFacultadId() + "." + curso.getGeograficaId();
            um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia dependencia = dependenciasBySede.get(sedeKey);
            if (dependencia == null) continue;
            horasDependencia.compute(dependencia.getDependenciaId(), (k, v) -> (v == null ? 0 : v) + cursoCargo.getHorasSemanales().intValue());
        }

        Map<Integer, BigDecimal> totalDependencia = (state.getControl().getModoLiquidacionId() == constLiquidarConFusion)
                ? calculateTotalDependenciaFusionado(legajoId, anho, mes, dependenciasBySede)
                : calculateTotalDependenciaSinFusion(legajoId, anho, mes, dependenciasBySede);

        if (!totalDependencia.isEmpty()) {
            calcularAdicionalesPorDependencia(legajoId, anho, mes, totalDependencia, horasDependencia, state);
        }

        for (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion cargoLiquidacion : getCargoLiquidacionesByLegajoUseCase.getCargosByLegajo(legajoId, anho, mes)) {
            calcularConceptosPorCargo(legajoId, anho, mes, cargoLiquidacion, state);
        }
    }

    private void calcularAdicionalesPorDependencia(Long legajoId, Integer anho, Integer mes, Map<Integer, BigDecimal> totalDependencia, Map<Integer, Integer> horasDependencia, LiquidacionState state) {
        Map<Integer, um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia> dependenciasById = getDependenciasByIdsUseCase.getDependenciasByIds(totalDependencia.keySet()).stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia::getDependenciaId, Function.identity()));
        Set<Integer> facultadIds = dependenciasById.values().stream().map(um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia::getFacultadId).collect(Collectors.toSet());
        List<um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoTabla> tablasAdicionales = adicionalCursoTablaService.findAllByFacultadesAndPeriodo(facultadIds, anho, mes);
        Map<Integer, um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoTabla> tablaPorFacultad = new HashMap<>();
        Map<String, um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoTabla> tablaPorFacultadYGeografica = new HashMap<>();
        for (um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoTabla tabla : tablasAdicionales) {
            if (tabla.getGeograficaId() == null) {
                tablaPorFacultad.put(tabla.getFacultadId(), tabla);
            } else {
                tablaPorFacultadYGeografica.put(tabla.getFacultadId() + "." + tabla.getGeograficaId(), tabla);
            }
        }

        for (Integer dependenciaId : totalDependencia.keySet()) {
            um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia dependencia = dependenciasById.get(dependenciaId);
            if (dependencia == null) continue;

            um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoTabla adicionalCursoTabla = tablaPorFacultadYGeografica.get(dependencia.getFacultadId() + "." + dependencia.getGeograficaId());
            if (adicionalCursoTabla == null) {
                adicionalCursoTabla = tablaPorFacultad.get(dependencia.getFacultadId());
            }

            if (adicionalCursoTabla != null) {
                Integer horas = horasDependencia.getOrDefault(dependenciaId, 0);
                BigDecimal totalCategoria = totalDependencia.get(dependenciaId);
                BigDecimal porcentaje = BigDecimal.ZERO;
                for (um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoRango adicionalCursoRango : Objects.requireNonNull(adicionalCursoTabla.getAdicionalCursoRangos())) {
                    if (horas >= adicionalCursoRango.getHorasDesde() && horas <= adicionalCursoRango.getHorasHasta()) {
                        porcentaje = adicionalCursoRango.getPorcentaje();
                        break;
                    }
                }
                BigDecimal adicional = totalCategoria.multiply(porcentaje).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
                if (adicional.compareTo(BigDecimal.ZERO) > 0) {
                    manageLiquidacionAdicionalUseCase.add(um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional.builder().legajoId(legajoId).anho(anho).mes(mes)
                            .dependenciaId(dependenciaId).adicional(adicional).build());
                    addItem(legajoId, anho, mes, CODIGO_BASICO, adicional, state);
                    BigDecimal antiguedad = adicional.multiply(state.getIndices().getFirst()).setScale(2, RoundingMode.HALF_UP);
                    if (antiguedad.compareTo(BigDecimal.ZERO) != 0) {
                        addItem(legajoId, anho, mes, CODIGO_ANTIGUEDAD, antiguedad, state);
                    }
                }
            }
        }
    }

    private void calcularConceptosPorCargo(Long legajoId, Integer anho, Integer mes, um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion cargoLiquidacion, LiquidacionState state) {
        BigDecimal valorMes = BigDecimal.ZERO;
        um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion categoria = cargoLiquidacion.getCategoria();
        assert categoria != null;

        BigDecimal basico = cargoLiquidacion.getCategoriaBasico().multiply(new BigDecimal(cargoLiquidacion.getJornada()));
        if (cargoLiquidacion.getHorasJornada().compareTo(BigDecimal.ZERO) > 0) {
            basico = basico.multiply(cargoLiquidacion.getHorasJornada());
        }
        if (categoria.getBasico().compareTo(basico) > 0) {
            basico = categoria.getBasico();
        }
        basico = basico.setScale(2, RoundingMode.HALF_UP);
        valorMes = valorMes.add(basico);
        addItem(legajoId, anho, mes, CODIGO_BASICO, basico, state);

        BigDecimal estadoDocente = categoria.getEstadoDocente();
        if (estadoDocente.compareTo(BigDecimal.ZERO) != 0) {
            addItem(legajoId, anho, mes, CODIGO_ESTADO_DOCENTE, estadoDocente, state);
            valorMes = valorMes.add(estadoDocente);
        }

        BigDecimal antiguedad = BigDecimal.ZERO;
        if (categoria.getNoDocente() == 1) {
            antiguedad = basico.multiply(state.getIndices().get(1).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP));
        } else if (categoria.getDocente() == 1) {
            antiguedad = basico.multiply(state.getIndices().getFirst()).setScale(2, RoundingMode.HALF_UP);
        }
        if (antiguedad.compareTo(BigDecimal.ZERO) != 0) {
            valorMes = valorMes.add(antiguedad);
            addItem(legajoId, anho, mes, CODIGO_ANTIGUEDAD, antiguedad, state);
        }

        if (esCargoEtec(categoria) && state.getControlEtec() != null) {
            boolean sinPresentismo = state.getEtecCategoriasSinPresentismo()
                    .contains(categoria.getCategoriaId());
            if (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service.CatalogoUniversosCargos.esCategoriaHorasEtec(categoria)) {
                state.getEtecAcumulado().acumularHoras(basico, antiguedad,
                        state.getControlEtec().getPorcentajePresentismo(),
                        state.getControlEtec().getPorcentajeAdicionalCarrera(),
                        state.getPorcentajeArraigoEtec(),
                        horasClaseEtec(legajoId, anho, mes, cargoLiquidacion),
                        sinPresentismo);
            } else {
                um.haberes.core.hexagonal.etec.asignacion_cargo.domain.model.EtecAsignacionCargo asignacion = asignacionEtec(legajoId, anho, mes,
                        categoria.getCategoriaId());
                BigDecimal horasCargo = asignacion == null || asignacion.getHorasCargo() == null
                        ? BigDecimal.ZERO : asignacion.getHorasCargo();
                state.getEtecAcumulado().acumularPuntos(basico, antiguedad,
                        state.getControlEtec().getPorcentajePresentismo(),
                        state.getControlEtec().getPorcentajeAdicionalCarrera(),
                        state.getPorcentajeArraigoEtec(),
                        horasCargo,
                        sinPresentismo);
                state.getEtecAcumulado().acumularAdicionalDirectivo(
                        adicionalDirectivo(asignacion, state.getControlEtec()));
            }
        }

        if (categoria.getNoDocente() == 1) {
            BigDecimal presentismo = basico.multiply(new BigDecimal(cargoLiquidacion.getPresentismo()).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP)).setScale(2, RoundingMode.HALF_UP);
            addItem(legajoId, anho, mes, CODIGO_PRESENTISMO, presentismo, state);
            valorMes = valorMes.add(presentismo);

            if (state.getNovedades().containsKey(CODIGO_PRESENTISMO) && "N".equals(state.getNovedades().get(CODIGO_PRESENTISMO).getValue())) {
                BigDecimal descuentoPresentismo = presentismo.negate();
                addItem(legajoId, anho, mes, CODIGO_DESCUENTO_PRESENTISMO, descuentoPresentismo, state);
            }
        }

        if (state.getNovedades().containsKey(CODIGO_HORAS_EXTRAS)) {
            int totalHoras = cargoLiquidacion.getJornada() == 1 ? 100 : 180;
            BigDecimal valorHora = valorMes.divide(new BigDecimal(totalHoras), 2, RoundingMode.HALF_UP);
            BigDecimal horasExtras = valorHora.multiply(state.getNovedades().get(CODIGO_HORAS_EXTRAS).getImporte()).setScale(2, RoundingMode.HALF_UP);
            addItem(legajoId, anho, mes, CODIGO_HORAS_EXTRAS, horasExtras, state);
        }
    }

    /**
     * Asignación vigente del cargo ETEC por puntos. La necesitan el prorrateo de la garantía y el
     * adicional directivo, que no viven en {@code cargo_liquidacion}.
     */
    private um.haberes.core.hexagonal.etec.asignacion_cargo.domain.model.EtecAsignacionCargo asignacionEtec(Long legajoId, Integer anho, Integer mes,
                                               Integer categoriaId) {
        return getEtecAsignacionCargoUseCase.getVigentesByLegajoAndPeriodo(legajoId, anho, mes).stream()
                .filter(asignacion -> Objects.equals(asignacion.getCategoriaId(), categoriaId))
                .findFirst()
                .orElse(null);
    }

    /** {@code básico del maestro de grado × veces del cargo}; cero si no corresponde. */
    private BigDecimal adicionalDirectivo(um.haberes.core.hexagonal.etec.asignacion_cargo.domain.model.EtecAsignacionCargo asignacion, um.haberes.core.hexagonal.etec.control_etec.domain.model.ControlEtec control) {
        if (asignacion == null || asignacion.getVecesBasicoMaestroGrado() == null
                || asignacion.getVecesBasicoMaestroGrado().signum() <= 0
                || control == null || control.getBasicoMaestroGrado() == null) {
            return BigDecimal.ZERO;
        }
        return control.getBasicoMaestroGrado()
                .multiply(asignacion.getVecesBasicoMaestroGrado())
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Agrega los conceptos propios de la ETEC por puntos (984 a 990) calculados sobre los cargos
     * con {@code categoria.puntos > 0}. Corre
     * después del básico y la antigüedad y antes de los totales parciales, para que entren en los
     * grupos remunerativos.
     */
    private void calcularConceptosEtec(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        Map<Integer, BigDecimal> conceptos = etecLiquidacionCalculatorUseCase.calcularYValidar(state.getEtecAcumulado(),
                aControlEtecCalculo(state.getControlEtec()), state.getCodigos().keySet());
        for (Map.Entry<Integer, BigDecimal> concepto : conceptos.entrySet()) {
            if (concepto.getValue() != null && concepto.getValue().compareTo(BigDecimal.ZERO) != 0) {
                addItem(legajoId, anho, mes, concepto.getKey(), concepto.getValue(), state);
            }
        }
    }

    private boolean esCargoEtec(um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion categoria) {
        return um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service.CatalogoUniversosCargos.esCategoriaEtec(categoria);
    }

    /**
     * Antes de borrar la liquidación anterior, verifica que el catálogo cacheado tenga todos los
     * códigos ETEC si el legajo tiene cargos ETEC. Así, un catálogo incompleto falla sin destruir
     * la liquidación previa.
     */
    private void validarCatalogoEtec(Long legajoId, Integer anho, Integer mes, LiquidacionState state) {
        boolean tieneCargoEtec = getCargoLiquidacionesByLegajoUseCase.getCargosByLegajo(legajoId, anho, mes).stream()
                .map(um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion::getCategoria)
                .anyMatch(this::esCargoEtec);
        if (!tieneCargoEtec) {
            return;
        }
        List<Integer> faltantes = etecLiquidacionCalculatorUseCase.codigosEtec().stream()
                .filter(codigoId -> !state.getCodigos().containsKey(codigoId))
                .toList();
        if (!faltantes.isEmpty()) {
            throw new IllegalStateException("Faltan códigos ETEC en el catálogo: " + faltantes
                    + ". Aplicar sql/010_codigos_etec.sql, sql/016_codigo_arraigo_etec.sql y "
                    + "sql/020_codigo_descuento_presentismo_etec.sql, y refrescar la caché de códigos.");
        }
    }

    /**
     * Horas de clase que originaron el cargo por horas ETEC (categoría marcada como
     * {@code etec_horas}), tomadas de los cursos
     * de la facultad 15 del legajo en la sede del cargo. Se recalculan con el mismo agrupador que usa
     * la generación, así que no hace falta persistirlas en el cargo.
     */
    private BigDecimal horasClaseEtec(Long legajoId, Integer anho, Integer mes,
                                      um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion cargoLiquidacion) {
        Integer geograficaId = cargoLiquidacion.getDependencia() == null ? null
                : cargoLiquidacion.getDependencia().getGeograficaId();
        return um.haberes.core.hexagonal.etec.hora_escala.domain.model.AgrupadorHorasEtec.horasEnSede(
                aCursosHorasEtec(getAllCursoCargosByLegajoUseCase.getAllCursoCargosByLegajo(legajoId, anho, mes)),
                legajoId, geograficaId);
    }

    private um.haberes.core.hexagonal.etec.liquidacion.domain.model.ControlEtecCalculo aControlEtecCalculo(um.haberes.core.hexagonal.etec.control_etec.domain.model.ControlEtec control) {
        if (control == null) {
            return null;
        }
        return um.haberes.core.hexagonal.etec.liquidacion.domain.model.ControlEtecCalculo.builder()
                .horasReferenciaCargo(control.getHorasReferenciaCargo())
                .garantia(control.getGarantia())
                .horasAdicionalCargaHoraria(control.getHorasAdicionalCargaHoraria())
                .valorHoraAdicionalCargaHoraria(control.getValorHoraAdicionalCargaHoraria())
                .build();
    }

    private List<um.haberes.core.hexagonal.etec.hora_escala.domain.model.CursoHorasEtec> aCursosHorasEtec(List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursos) {
        if (cursos == null) {
            return List.of();
        }
        return cursos.stream()
                .map(cursoCargo -> {
                    var curso = cursoCargo.getCurso();
                    return um.haberes.core.hexagonal.etec.hora_escala.domain.model.CursoHorasEtec.builder()
                            .legajoId(cursoCargo.getLegajoId())
                            .horasSemanales(cursoCargo.getHorasSemanales())
                            .facultadId(curso == null ? null : curso.getFacultadId())
                            .geograficaId(curso == null ? null : curso.getGeograficaId())
                            .cursoId(curso == null ? null : curso.getCursoId())
                            .build();
                })
                .toList();
    }

    /**
     * Genera los cargos del universo docente (incluye ETEC, que también es docente) delegando en
     * el orquestador polimórfico de {@code cargo_liquidacion}.
     */
    @Transactional
    public void generateCargosDocentes(Long legajoId, Integer anho, Integer mes) {
        generarCargosLegajoUseCase.generar(Set.of(um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.UniversoCargos.DOCENTE, um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.UniversoCargos.ETEC),
                legajoId, anho, mes);
    }

    /**
     * Genera los cargos del universo no docente delegando en el orquestador polimórfico de
     * {@code cargo_liquidacion}.
     */
    @Transactional
    public void generateCargosNoDocentes(Long legajoId, Integer anho, Integer mes) {
        generarCargosLegajoUseCase.generar(Set.of(um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.UniversoCargos.NO_DOCENTE), legajoId, anho, mes);
    }

    @Transactional
    public void deleteNovedadDuplicada(Integer anho, Integer mes) {
        for (um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadDuplicada novedadDuplicada : getNovedadesDuplicadasUseCase.findAllByPeriodo(anho, mes)) {
            getNovedadesByLegajoAndCodigoUseCase.getNovedadesByLegajoAndCodigo(novedadDuplicada.getLegajoId(), anho, mes, novedadDuplicada.getCodigoId())
                    .stream().skip(1).forEach(novedad -> deleteNovedadUseCase.deleteNovedad(novedad.getNovedadId()));
        }
    }

    @Transactional
    public void desmarcaPeriodo(Integer anho, Integer mes) {
        List<um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl> legajos = legajoControlQueryUseCase.findAllByPeriodo(anho, mes);
        for (um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl legajoControl : legajos) {
            legajoControl.setLiquidado((byte) 0);
        }
        manageLegajoControlUseCase.saveAll(legajos);
    }

    /**
     * Alias legado del generador SIJP: conserva la firma de {@code MakeLiquidacionController} y
     * escribe el archivo de la variante normal en {@code path.files}. El frontend usa el endpoint
     * {@code GET /api/haberes/core/sijp/{anho}/{mes}/{variante}}, que no toca disco.
     */
    public String generateSIJP(Integer anho, Integer mes) {
        um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ArchivoSijp archivo = generarArchivoSijpUseCase.generar(anho, mes, um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.VarianteSijp.NORMAL);
        String base = environment.getProperty("path.files", "/tmp/");
        Path destino = Path.of(base, archivo.getNombreArchivo());
        try {
            Files.createDirectories(destino.getParent());
            Files.write(destino, archivo.getContenido());
        } catch (IOException e) {
            throw new um.haberes.core.hexagonal.liquidaciones.sijp.application.exception.SijpException("No se pudo escribir el archivo SIJP: " + e.getMessage());
        }
        return destino.toString();
    }

    private void addItem(Long legajoId, Integer anho, Integer mes, Integer codigoId, BigDecimal importe, LiquidacionState state) {
        log.debug("Processing MakeLiquidacionService.addItem");
        um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item item = state.getItems().computeIfAbsent(codigoId, k -> new um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item(null, legajoId, anho, mes, k, state.getCodigos().get(k).getNombre(), BigDecimal.ZERO, null, null));
        item.setImporte(item.getImporte().add(importe).setScale(2, RoundingMode.HALF_UP));
        log.debug("ItemEntity -> {}", item.jsonify());
    }

    private void setItem(Long legajoId, Integer anho, Integer mes, Integer codigoId, BigDecimal importe, LiquidacionState state) {
        log.debug("Processing MakeLiquidacionService.setItem");
        um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item item = state.getItems().computeIfAbsent(codigoId, k -> new um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item(null, legajoId, anho, mes, k, state.getCodigos().get(k).getNombre(), BigDecimal.ZERO, null, null));
        item.setImporte(importe.setScale(2, RoundingMode.HALF_UP));
        log.debug("Item -> {}", item.jsonify());
    }

    private BigDecimal getItemValue(Integer codigoId, LiquidacionState state) {
        return Optional.ofNullable(state.getItems().get(codigoId)).map(um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item::getImporte).orElse(BigDecimal.ZERO);
    }

    private BigDecimal sumarItemsPorGrupo(List<um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo> grupo, Set<Integer> codigosExcluidos, LiquidacionState state) {
        return grupo.stream()
                .map(um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo::getCodigoId)
                .filter(id -> !codigosExcluidos.contains(id))
                .map(codigoId -> getItemValue(codigoId, state))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<Integer, BigDecimal> calculateTotalDependenciaFusionado(Long legajoId, Integer anho, Integer mes, Map<String, um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia> dependenciasBySede) {
        Map<Integer, BigDecimal> totalDependencia = new HashMap<>();
        List<um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion> cursoFusions = getCursoFusionsByLegajoUseCase.getCursoFusionsByLegajo(legajoId, anho, mes);
        if (cursoFusions.isEmpty()) return totalDependencia;

        Set<Integer> categoriaIds = cursoFusions.stream().map(um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion::getCategoriaId).collect(Collectors.toSet());
        Map<Integer, um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo> categoriaPeriodos = categoriaPeriodoService.findAllByCategoriaIdsAndPeriodo(categoriaIds, anho, mes).stream().collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo::getCategoriaId, Function.identity()));
        Map<Integer, um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria> categorias = getCategoriasByCategoriaIdsUseCase.getCategoriasByCategoriaIds(categoriaIds).stream().collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria::getCategoriaId, Function.identity()));

        for (um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion cursoFusion : cursoFusions) {
            um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia dependencia = dependenciasBySede.get(cursoFusion.getFacultadId() + "." + cursoFusion.getGeograficaId());
            if (dependencia == null) continue;
            BigDecimal basico = Optional.ofNullable(categoriaPeriodos.get(cursoFusion.getCategoriaId())).map(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo::getBasico)
                    .orElseGet(() -> Optional.ofNullable(categorias.get(cursoFusion.getCategoriaId())).map(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria::getBasico).orElse(BigDecimal.ZERO));
            totalDependencia.compute(dependencia.getDependenciaId(), (k, v) -> (v == null) ? basico : v.add(basico));
        }
        totalDependencia.replaceAll((k, v) -> v.setScale(2, RoundingMode.HALF_UP));
        return totalDependencia;
    }

    private Map<Integer, BigDecimal> calculateTotalDependenciaSinFusion(Long legajoId, Integer anho, Integer mes, Map<String, um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia> dependenciasBySede) {
        Map<Integer, BigDecimal> totalDependencia = new HashMap<>();
        List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursoCargos = getAllCursoCargosByLegajoUseCase.getAllCursoCargosByLegajo(legajoId, anho, mes);
        if (cursoCargos.isEmpty()) return totalDependencia;

        Set<Integer> categoriaIds = cursoCargos.stream().map(um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo::getCategoriaId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (categoriaIds.isEmpty()) return totalDependencia;

        Map<Integer, um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo> categoriaPeriodos = categoriaPeriodoService.findAllByCategoriaIdsAndPeriodo(categoriaIds, anho, mes).stream().collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo::getCategoriaId, Function.identity()));
        Map<Integer, um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria> categorias = getCategoriasByCategoriaIdsUseCase.getCategoriasByCategoriaIds(categoriaIds).stream().collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria::getCategoriaId, Function.identity()));

        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursoCargos) {
            if (cursoCargo.getCategoriaId() != null) {
                var curso = cursoCargo.getCurso();
                if (curso == null) continue;
                um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia dependencia = dependenciasBySede.get(curso.getFacultadId() + "." + curso.getGeograficaId());
                if (dependencia == null) continue;
                BigDecimal basico = Optional.ofNullable(categoriaPeriodos.get(cursoCargo.getCategoriaId())).map(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo::getBasico)
                        .orElseGet(() -> Optional.ofNullable(categorias.get(cursoCargo.getCategoriaId())).map(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria::getBasico).orElse(BigDecimal.ZERO));
                totalDependencia.compute(dependencia.getDependenciaId(), (k, v) -> (v == null) ? basico : v.add(basico));
            }
        }
        totalDependencia.replaceAll((k, v) -> v.setScale(2, RoundingMode.HALF_UP));
        return totalDependencia;
    }

    /**
     * Jubilación secundaria ETEC: corresponde el 2% adicional cuando el legajo acumula más horas
     * semanales en la ETEC (facultad 15) que en el resto de las facultades. A las horas de
     * {@code curso_cargo} del período se suman las horas fijas del cargo ETEC por puntos
     * ({@code etec_asignacion_cargo.horas_cargo}), que no tienen curso asociado: preceptores,
     * secretarios y directivos de la ETEC se liquidan por puntos. Exige que el legajo tenga al
     * menos un cargo ETEC liquidado.
     */
    private boolean evaluarJubilacionSecundaria(Long legajoId, Integer anho, Integer mes,
                                                LiquidacionState state) {
        return state.getEtecAcumulado().hayCargos()
                && tieneMasHorasEtecQueOtras(getAllCursoCargosByLegajoUseCase.getAllCursoCargosByLegajo(legajoId, anho, mes),
                        state.getEtecAcumulado().getHorasCargoPuntos());
    }

    static boolean tieneMasHorasEtecQueOtras(List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursos) {
        return tieneMasHorasEtecQueOtras(cursos, BigDecimal.ZERO);
    }

    /**
     * @param horasEtecPuntos horas semanales del cargo ETEC por puntos vigente en el período; se
     *                        suman a las horas de los cursos de la facultad 15.
     */
    static boolean tieneMasHorasEtecQueOtras(List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursos, BigDecimal horasEtecPuntos) {
        BigDecimal horasEtec = horasEtecPuntos == null ? BigDecimal.ZERO : horasEtecPuntos;
        BigDecimal horasOtras = BigDecimal.ZERO;
        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursos) {
            var curso = cursoCargo.getCurso();
            if (curso == null || curso.getFacultadId() == null) {
                continue;
            }
            BigDecimal horas = cursoCargo.getHorasSemanales() == null
                    ? BigDecimal.ZERO : cursoCargo.getHorasSemanales();
            if (um.haberes.core.hexagonal.etec.hora_escala.domain.model.AgrupadorHorasEtec.FACULTAD_ETEC.equals(curso.getFacultadId())) {
                horasEtec = horasEtec.add(horas);
            } else {
                horasOtras = horasOtras.add(horas);
            }
        }
        return horasEtec.compareTo(BigDecimal.ZERO) > 0
                && horasEtec.compareTo(horasOtras) > 0;
    }

    /**
     * ETEC a los efectos del tipo de empresa 7 del LSD y de las contribuciones: el legajo tiene
     * jubilación secundaria (código 70) y no tiene básico de otras facultades.
     */
    public boolean evaluateEtec(LiquidacionState state) {
        boolean hasCargoClaseInFacultades = false;
        for (um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle detalle : state.getCargoClases()) {
            if (detalle.getFacultadId() != 6) {
                hasCargoClaseInFacultades = true;
            }
        }
        Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> items = state.getItems();
        boolean hasBasico = hasCargoClaseInFacultades && items.containsKey(CODIGO_BASICO) && items.get(CODIGO_BASICO).getImporte().compareTo(BigDecimal.ZERO) != 0;
        boolean hasEtec = items.containsKey(CODIGO_JUBILACION_SECUNDARIO)
                && items.get(CODIGO_JUBILACION_SECUNDARIO).getImporte().compareTo(BigDecimal.ZERO) != 0;
        return hasEtec && !hasBasico;
    }

}
