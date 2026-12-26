/**
 *
 */
package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.ContableLegacyUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.GetLiquidacionAdicionalUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in.GetCodigoGrupoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseDetalleUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseUseCase;
import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import um.haberes.core.util.Proporcion;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.imputacion.CargoClaseImputacionDto;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.imputacion.CargoImputacionDto;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.imputacion.CodigoImputacionDetalleDto;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.imputacion.ImputacionIndividualResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.imputacion.TotalesImputacionDto;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetCuentaMovimientosExternosUseCase;
import um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.ports.in.GetAllCargoClaseImputacionesUseCase;
import um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.ports.in.CreateCargoClaseImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.ports.in.UpdateCargoClaseImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.ports.in.GetAllCategoriaImputacionesUseCase;
import um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.ports.in.CreateCategoriaImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.ports.in.UpdateCategoriaImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.ports.in.GetAllCodigoImputacionesUseCase;
import um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.ports.in.CreateCodigoImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.ports.in.UpdateCodigoImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.ports.in.FindLegajoCargoClaseImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.ports.in.CreateLegajoCargoClaseImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.ports.in.DeleteLegajoCargoClaseImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.ports.in.DeleteLegajoCargoClaseImputacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.ports.in.FindLegajoCategoriaImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.ports.in.CreateLegajoCategoriaImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.ports.in.DeleteLegajoCategoriaImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.ports.in.DeleteLegajoCategoriaImputacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.ports.in.FindLegajoCodigoImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.ports.in.CreateLegajoCodigoImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.ports.in.DeleteLegajoCodigoImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.ports.in.DeleteLegajoCodigoImputacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.domain.ports.in.GetLegajoContabilidadByUniqueUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.domain.ports.in.CreateLegajoContabilidadUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.GetActividadByUniqueUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.UpdateActividadUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetAllCategoriasUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetAllCodigosUseCase;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.in.DesignacionToolUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoAndCodigosUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByUniqueKeyUseCase;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetAllDependenciasUseCase;

/**
 * @author daniel
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class ContableService implements ContableLegacyUseCase {

    private final FindLegajoCargoClaseImputacionesByLegajoUseCase findLegajoCargoClaseImputacionesByLegajoUseCase;
    private final CreateLegajoCargoClaseImputacionUseCase createLegajoCargoClaseImputacionUseCase;
    private final DeleteLegajoCargoClaseImputacionesByLegajoUseCase deleteLegajoCargoClaseImputacionesByLegajoUseCase;
    private final DeleteLegajoCargoClaseImputacionesByPeriodoUseCase deleteLegajoCargoClaseImputacionesByPeriodoUseCase;
    private final FindLegajoCategoriaImputacionesByLegajoUseCase findLegajoCategoriaImputacionesByLegajoUseCase;
    private final CreateLegajoCategoriaImputacionUseCase createLegajoCategoriaImputacionUseCase;
    private final DeleteLegajoCategoriaImputacionesByLegajoUseCase deleteLegajoCategoriaImputacionesByLegajoUseCase;
    private final DeleteLegajoCategoriaImputacionesByPeriodoUseCase deleteLegajoCategoriaImputacionesByPeriodoUseCase;
    private final FindLegajoCodigoImputacionesByLegajoUseCase findLegajoCodigoImputacionesByLegajoUseCase;
    private final CreateLegajoCodigoImputacionUseCase createLegajoCodigoImputacionUseCase;
    private final DeleteLegajoCodigoImputacionesByLegajoUseCase deleteLegajoCodigoImputacionesByLegajoUseCase;
    private final DeleteLegajoCodigoImputacionesByPeriodoUseCase deleteLegajoCodigoImputacionesByPeriodoUseCase;
    private final GetItemByUniqueKeyUseCase getItemByUniqueKeyUseCase;
    private final GetItemsByLegajoAndCodigosUseCase getItemsByLegajoAndCodigosUseCase;
    private final DesignacionToolUseCase designacionToolUseCase;
    private final GetLiquidacionByUniqueKeyUseCase getLiquidacionByUniqueKeyUseCase;
    private final GetCargoLiquidacionesByLegajoUseCase getCargoLiquidacionesByLegajoUseCase;
    private final GetAllCategoriaImputacionesUseCase getAllCategoriaImputacionesUseCase;
    private final CreateCategoriaImputacionUseCase createCategoriaImputacionUseCase;
    private final UpdateCategoriaImputacionUseCase updateCategoriaImputacionUseCase;
    private final CargoClaseDetalleUseCase cargoClaseDetalleUseCase;
    private final GetAllCargoClaseImputacionesUseCase getAllCargoClaseImputacionesUseCase;
    private final CreateCargoClaseImputacionUseCase createCargoClaseImputacionUseCase;
    private final UpdateCargoClaseImputacionUseCase updateCargoClaseImputacionUseCase;
    private final GetActividadByUniqueUseCase getActividadByUniqueUseCase;
    private final UpdateActividadUseCase updateActividadUseCase;
    private final GetAllCodigosUseCase getAllCodigosUseCase;
    private final GetAllCodigoImputacionesUseCase getAllCodigoImputacionesUseCase;
    private final CreateCodigoImputacionUseCase createCodigoImputacionUseCase;
    private final UpdateCodigoImputacionUseCase updateCodigoImputacionUseCase;
    private final GetLegajoContabilidadByUniqueUseCase getLegajoContabilidadByUniqueUseCase;
    private final CreateLegajoContabilidadUseCase createLegajoContabilidadUseCase;
    private final GetCodigoGrupoUseCase getCodigoGrupoUseCase;
    private final GetLiquidacionAdicionalUseCase getLiquidacionAdicionalUseCase;
    private final GetCuentaMovimientosExternosUseCase getCuentaMovimientosExternosUseCase;
    private final GetAllCategoriasUseCase getAllCategoriasUseCase;
    private final CargoClaseUseCase cargoClaseUseCase;
    private final GetAllFacultadesUseCase getAllFacultadesUseCase;
    private final GetAllGeograficasUseCase getAllGeograficasUseCase;
    private final GetAllDependenciasUseCase getAllDependenciasUseCase;

    @Transactional
    public void generateByLegajo(Long legajoId, Integer anho, Integer mes) {
        um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion = getLiquidacionByUniqueKeyUseCase.getLiquidacionByUniqueKey(legajoId, anho, mes)
                .orElseGet(() -> new um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion());
        Map<String, um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.model.CategoriaImputacion> categoriaImputaciones = getAllCategoriaImputacionesUseCase.getAllCategoriaImputaciones().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.model.CategoriaImputacion::key, imputacion -> imputacion));
        Map<String, um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.model.CargoClaseImputacion> cargoClaseImputaciones = getAllCargoClaseImputacionesUseCase.getAllCargoClaseImputaciones().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.model.CargoClaseImputacion::key, imputacion -> imputacion));
        Map<String, um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion> codigoImputaciones = getAllCodigoImputacionesUseCase.getAllCodigoImputaciones().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion::key, imputacion -> imputacion));
        Map<Integer, um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo> codigos = getAllCodigosUseCase.getAllCodigos().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo::getCodigoId, codigo -> codigo));

        boolean docenteEtec = getItemByUniqueKeyUseCase.getItemByUniqueKey(legajoId, anho, mes, 29).isPresent();
        if (!docenteEtec) {
            log.debug("Sin ETEC");
        }

        List<BigDecimal> indices = designacionToolUseCase.indiceAntiguedad(legajoId, anho, mes);
        BigDecimal indiceAntiguedad = indices.get(0);
        BigDecimal anhos = indices.get(1);

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal totalAdministrativo = BigDecimal.ZERO;
        BigDecimal totalDocente = BigDecimal.ZERO;
        BigDecimal totalRemunerativo = BigDecimal.ZERO;
        BigDecimal totalNoRemunerativo = BigDecimal.ZERO;
        boolean sinBasico = true;

        Map<String, Proporcion> proporciones = new HashMap<>();
        Map<String, Proporcion> proporcionesAdministrativo = new HashMap<String, Proporcion>();
        Map<String, Proporcion> proporcionesDocente = new HashMap<String, Proporcion>();

        BigDecimal remunerativo = liquidacion.getTotalRemunerativo();

        deleteAllByLegajo(legajoId, anho, mes);

        if (remunerativo.compareTo(BigDecimal.ZERO) == 0)
            return;

        // ControlEntity de adicional horario para aplicar una sola vez
        Map<String, um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional> liquidacionAdicionalMap = new HashMap<>();

        for (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion cargoLiquidacion : getCargoLiquidacionesByLegajoUseCase.getCargosByLegajo(legajoId, anho, mes)) {
            var dependencia = cargoLiquidacion.getDependencia();
            Byte docente = cargoLiquidacion.getCategoria().getDocente();
            String key = dependencia.getDependenciaId() + "." + dependencia.getFacultadId() + "."
                    + dependencia.getGeograficaId() + "." + cargoLiquidacion.getCategoriaId();
            if (!categoriaImputaciones.containsKey(key)) {
                um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.model.CategoriaImputacion imputacion = createCategoriaImputacionUseCase
                        .createCategoriaImputacion(new um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.model.CategoriaImputacion(null, dependencia.getDependenciaId(), dependencia.getFacultadId(),
                                dependencia.getGeograficaId(), cargoLiquidacion.getCategoriaId(), null, null));
                categoriaImputaciones.put(key,
                        updateCategoriaImputacionUseCase.updateCategoriaImputacion(imputacion.getCategoriaImputacionId(),
                                new um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.model.CategoriaImputacion(imputacion.getCategoriaImputacionId(),
                                        dependencia.getDependenciaId(), dependencia.getFacultadId(),
                                        dependencia.getGeograficaId(), cargoLiquidacion.getCategoriaId(),
                                        new BigDecimal(imputacion.getCategoriaImputacionId()),
                                        new BigDecimal(imputacion.getCategoriaImputacionId()))).orElseThrow());
            }
            um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.model.CategoriaImputacion categoriaImputacion = categoriaImputaciones.get(key);

            Proporcion proporcion = null;
            Proporcion proporcionDocente = null;
            Proporcion proporcionAdministrativo = null;

            key = dependencia.getDependenciaId() + "." + dependencia.getFacultadId() + "."
                    + dependencia.getGeograficaId() + "." + docente;
            // Proporción General
            if (!proporciones.containsKey(key)) {
                proporciones.put(key, Proporcion.builder().dependenciaId(dependencia.getDependenciaId()).facultadId(dependencia.getFacultadId()).geograficaId(dependencia.getGeograficaId()).docente(docente).total(BigDecimal.ZERO).porcentaje(BigDecimal.ZERO).build());
            }
            proporcion = proporciones.get(key);

            // Proporción Docente
            if (docente == 1) {
                if (!proporcionesDocente.containsKey(key)) {
                    proporcionesDocente.put(key,
                            Proporcion.builder().dependenciaId(dependencia.getDependenciaId()).facultadId(dependencia.getFacultadId()).geograficaId(dependencia.getGeograficaId()).docente(docente).total(BigDecimal.ZERO).porcentaje(BigDecimal.ZERO).build());
                }
                proporcionDocente = proporcionesDocente.get(key);
            }
            // Proporción No Docente
            if (docente == 0) {
                if (!proporcionesAdministrativo.containsKey(key)) {
                    proporcionesAdministrativo.put(key,
                            Proporcion.builder().dependenciaId(dependencia.getDependenciaId()).facultadId(dependencia.getFacultadId()).geograficaId(dependencia.getGeograficaId()).docente(docente).total(BigDecimal.ZERO).porcentaje(BigDecimal.ZERO).build());
                }
                proporcionAdministrativo = proporcionesAdministrativo.get(key);
            }

            BigDecimal multiplicador = new BigDecimal(cargoLiquidacion.getJornada());
            if (cargoLiquidacion.getHorasJornada().compareTo(BigDecimal.ZERO) != 0) {
                multiplicador = cargoLiquidacion.getHorasJornada();
            }
            log.debug("Multiplicador={}", multiplicador);

            um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.model.LegajoCategoriaImputacion imputacion = new um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.model.LegajoCategoriaImputacion(null, cargoLiquidacion.getLegajoId(),
                    cargoLiquidacion.getAnho(), cargoLiquidacion.getMes(), dependencia.getDependenciaId(),
                    dependencia.getFacultadId(), dependencia.getGeograficaId(), cargoLiquidacion.getCategoriaId(),
                    categoriaImputacion.getCuentaSueldos(),
                    cargoLiquidacion.getCategoriaBasico().multiply(multiplicador)
                            .setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.ZERO, categoriaImputacion.getCuentaAportes());

            BigDecimal basico = imputacion.getBasico();
            if (cargoLiquidacion.getCategoria().getDocente() == 1) {
                imputacion.setAntiguedad(basico.multiply(indiceAntiguedad).setScale(2, RoundingMode.HALF_UP));
            } else {
                imputacion.setAntiguedad(basico.multiply(anhos).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP));
            }
            // Toma el adicional de carga horaria si está disponible
            String keyAdicional = legajoId + "." + anho + "." + mes + "." + dependencia.getDependenciaId();
            try {
                if (!liquidacionAdicionalMap.containsKey(keyAdicional)) {
                    um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional liquidacionAdicional = getLiquidacionAdicionalUseCase.findByDependencia(legajoId, anho, mes, dependencia.getDependenciaId());
                    liquidacionAdicionalMap.put(keyAdicional, liquidacionAdicional);
                    basico = basico.add(liquidacionAdicional.getAdicional()).setScale(2, RoundingMode.HALF_UP);
                    imputacion.setBasico(basico);
                    BigDecimal antiguedadAdicional = BigDecimal.ZERO;
                    antiguedadAdicional = liquidacionAdicional.getAdicional().multiply(indices.get(0)).setScale(2, RoundingMode.HALF_UP);
                    imputacion.setAntiguedad(imputacion.getAntiguedad().add(antiguedadAdicional).setScale(2, RoundingMode.HALF_UP));
                }
            } catch (um.haberes.core.hexagonal.liquidaciones.adicional.application.exception.LiquidacionAdicionalException e) {
            }

            // registra imputacion
            if (basico.compareTo(BigDecimal.ZERO) != 0) {
                imputacion = createLegajoCategoriaImputacionUseCase.createLegajoCategoriaImputacion(imputacion);
            }

            proporcion.setTotal(proporcion.getTotal().add(basico));
            total = total.add(basico);
            if (docente == 1) {
                proporcionDocente.setTotal(proporcionDocente.getTotal().add(basico));
                totalDocente = totalDocente.add(basico);
            }
            if (docente == 0) {
                proporcionAdministrativo.setTotal(proporcionAdministrativo.getTotal().add(basico));
                totalAdministrativo = totalAdministrativo.add(basico);
            }
            totalRemunerativo = totalRemunerativo.add(basico).add(imputacion.getAntiguedad());
        }

        for (um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle detalle : cargoClaseDetalleUseCase.findAllByLegajo(legajoId, anho, mes)) {
            um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.model.CargoClaseImputacion cargoClaseImputacion = null;
            String key = detalle.getDependenciaId() + "." + detalle.getFacultadId() + "." + detalle.getGeograficaId()
                    + "." + detalle.getCargoClaseId();
            if (!cargoClaseImputaciones.containsKey(key)) {
                um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.model.CargoClaseImputacion imputacion = createCargoClaseImputacionUseCase
                        .createCargoClaseImputacion(new um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.model.CargoClaseImputacion(null, detalle.getDependenciaId(), detalle.getFacultadId(),
                                detalle.getGeograficaId(), detalle.getCargoClaseId(), null, null));
                cargoClaseImputaciones.put(key, updateCargoClaseImputacionUseCase.updateCargoClaseImputacion(
                        imputacion.getCargoClaseImputacionId(),
                        new um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.model.CargoClaseImputacion(imputacion.getCargoClaseImputacionId(), detalle.getDependenciaId(),
                                detalle.getFacultadId(), detalle.getGeograficaId(), detalle.getCargoClaseId(),
                                new BigDecimal(imputacion.getCargoClaseImputacionId()),
                                new BigDecimal(imputacion.getCargoClaseImputacionId()))).orElseThrow());
            }
            cargoClaseImputacion = cargoClaseImputaciones.get(key);

            Proporcion proporcion = null;
            Proporcion proporcionDocente = null;

            Byte docente = 1;
            key = detalle.getDependenciaId() + "." + detalle.getFacultadId() + "." + detalle.getGeograficaId() + "."
                    + docente;
            // Proporción General
            if (!proporciones.containsKey(key)) {
                proporciones.put(key, Proporcion.builder().dependenciaId(detalle.getDependenciaId()).facultadId(detalle.getFacultadId()).geograficaId(detalle.getGeograficaId()).docente(docente).total(BigDecimal.ZERO).porcentaje(BigDecimal.ZERO).build());
            }
            proporcion = proporciones.get(key);

            // Proporción Docente
            if (!proporcionesDocente.containsKey(key)) {
                proporcionesDocente.put(key, Proporcion.builder().dependenciaId(detalle.getDependenciaId()).facultadId(detalle.getFacultadId()).geograficaId(detalle.getGeograficaId()).docente(docente).total(BigDecimal.ZERO).porcentaje(BigDecimal.ZERO).build());
            }
            proporcionDocente = proporcionesDocente.get(key);

            BigDecimal basico = detalle.getValorHora()
                    .multiply(new BigDecimal(detalle.getHoras()).setScale(2, RoundingMode.HALF_UP));
            um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.model.LegajoCargoClaseImputacion imputacion = new um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.model.LegajoCargoClaseImputacion(null, detalle.getLegajoId(),
                    detalle.getAnho(), detalle.getMes(), detalle.getDependenciaId(), detalle.getFacultadId(),
                    detalle.getGeograficaId(), detalle.getCargoClaseId(), cargoClaseImputacion.getCuentaSueldos(),
                    basico, basico.multiply(indiceAntiguedad).setScale(2, RoundingMode.HALF_UP),
                    cargoClaseImputacion.getCuentaAportes());
            if (basico.compareTo(BigDecimal.ZERO) != 0) {
                createLegajoCargoClaseImputacionUseCase.createLegajoCargoClaseImputacion(imputacion);
                proporcion.setTotal(proporcion.getTotal().add(imputacion.getBasico()));
                total = total.add(imputacion.getBasico());
                proporcionDocente.setTotal(proporcionDocente.getTotal().add(imputacion.getBasico()));
                totalDocente = totalDocente.add(imputacion.getBasico());
                totalRemunerativo = totalRemunerativo.add(imputacion.getBasico()).add(imputacion.getAntiguedad());
            }
        }
        if (proporciones.isEmpty() && proporcionesDocente.isEmpty() && proporcionesAdministrativo.isEmpty()) {
            um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad actividad = getActividadByUniqueUseCase.findByUnique(legajoId, anho, mes);
            if (actividad.getDependenciaId() == null) {
                if (docenteEtec) {
                    actividad.setDependenciaId(46);
                } else {
                    actividad.setDependenciaId(10);
                }
                actividad = updateActividadUseCase.update(actividad, actividad.getActividadId());
            }
            var dependencia = actividad.getDependencia();
            if (dependencia.getFacultadId() > 0) {
                String key = dependencia.getDependenciaId() + "." + dependencia.getFacultadId() + "."
                        + dependencia.getGeograficaId() + ".0";
                proporciones.put(key, Proporcion.builder().dependenciaId(dependencia.getDependenciaId()).facultadId(dependencia.getFacultadId()).geograficaId(dependencia.getGeograficaId()).docente((byte) 0).total(BigDecimal.ZERO).porcentaje(BigDecimal.ZERO).build());
                proporcionesAdministrativo.put(key,
                        Proporcion.builder().dependenciaId(dependencia.getDependenciaId()).facultadId(dependencia.getFacultadId()).geograficaId(dependencia.getGeograficaId()).docente((byte) 0).total(BigDecimal.ZERO).porcentaje(BigDecimal.ZERO).build());
                key = dependencia.getDependenciaId() + "." + dependencia.getFacultadId() + "."
                        + dependencia.getGeograficaId() + ".1";
                proporcionesDocente.put(key, Proporcion.builder().dependenciaId(dependencia.getDependenciaId()).facultadId(dependencia.getFacultadId()).geograficaId(dependencia.getGeograficaId()).docente((byte) 1).total(BigDecimal.ZERO).porcentaje(BigDecimal.ZERO).build());
            }
            sinBasico = false;
        }
        for (Proporcion proporcion : proporciones.values()) {
            if (total.compareTo(BigDecimal.ZERO) == 0) {
                proporcion.setPorcentaje(BigDecimal.ONE);
            } else {
                proporcion.setPorcentaje(proporcion.getTotal().divide(total, 5, RoundingMode.HALF_UP));
            }
        }
        for (Proporcion proporcionDocente : proporcionesDocente.values()) {
            if (totalDocente.compareTo(BigDecimal.ZERO) == 0) {
                proporcionDocente.setPorcentaje(BigDecimal.ONE);
            } else {
                proporcionDocente
                        .setPorcentaje(proporcionDocente.getTotal().divide(totalDocente, 5, RoundingMode.HALF_UP));
            }
        }
        for (Proporcion proporcionAdministrativo : proporcionesAdministrativo.values()) {
            if (totalAdministrativo.compareTo(BigDecimal.ZERO) == 0) {
                proporcionAdministrativo.setPorcentaje(BigDecimal.ONE);
            } else {
                proporcionAdministrativo.setPorcentaje(
                        proporcionAdministrativo.getTotal().divide(totalAdministrativo, 5, RoundingMode.HALF_UP));
            }
        }

        List<Integer> codigoIdRemunerativos = getCodigoGrupoUseCase.findAllByRemunerativo((byte) 1).stream().map(um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo::getCodigoId).toList();
        List<Integer> codigoIdNoRemunerativos = getCodigoGrupoUseCase.findAllByNoRemunerativo((byte) 1).stream().map(um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo::getCodigoId).toList();
        List<Integer> codigoIds = Stream.concat(codigoIdRemunerativos.stream(), codigoIdNoRemunerativos.stream()).collect(Collectors.toList());
        if (sinBasico) {
            codigoIds.removeIf(codigoId -> codigoId < 3);
        }

        for (um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item item : getItemsByLegajoAndCodigosUseCase.getItemsByLegajoAndCodigos(legajoId, anho, mes, codigoIds)) {
            um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo codigo = new um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo();
            if (codigos.containsKey(item.getCodigoId())) {
                codigo = codigos.get(item.getCodigoId());
            }

            // Si el código es docente y no docente
            if ((codigo.getDocente() == 0 && codigo.getNoDocente() == 0)
                    || (codigo.getDocente() == 1 && codigo.getNoDocente() == 1)) {
                log.debug("Proporciones={}", proporciones);
                for (Proporcion proporcion : proporciones.values()) {
                    String key = proporcion.getDependenciaId() + "." + proporcion.getFacultadId() + "."
                            + proporcion.getGeograficaId() + "." + item.getCodigoId();
                    if (!codigoImputaciones.containsKey(key)) {
                        um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion imputacion = createCodigoImputacionUseCase.createCodigoImputacion(
                                new um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion(null, proporcion.getDependenciaId(), proporcion.getFacultadId(),
                                        proporcion.getGeograficaId(), item.getCodigoId(), null, null, null, null));
                        codigoImputaciones.put(key, updateCodigoImputacionUseCase.updateCodigoImputacion(imputacion.getCodigoImputacionId(),
                                new um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion(imputacion.getCodigoImputacionId(), imputacion.getDependenciaId(),
                                        imputacion.getFacultadId(), imputacion.getGeograficaId(),
                                        imputacion.getCodigoId(), new BigDecimal(imputacion.getCodigoImputacionId()),
                                        new BigDecimal(imputacion.getCodigoImputacionId()),
                                        new BigDecimal(imputacion.getCodigoImputacionId()),
                                        new BigDecimal(imputacion.getCodigoImputacionId()))).orElseThrow());

                    }

                    um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion codigoImputacion = codigoImputaciones.get(key);

                    um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion legajoCodigoImputacion = new um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion(null, item.getLegajoId(),
                            item.getAnho(), item.getMes(), proporcion.getDependenciaId(), proporcion.getFacultadId(),
                            proporcion.getGeograficaId(), item.getCodigoId(), null,
                            item.getImporte().multiply(proporcion.getPorcentaje()).setScale(2, RoundingMode.HALF_UP),
                            null);
                    if (proporcion.getDocente() == 1) {
                        legajoCodigoImputacion.setCuentaSueldos(codigoImputacion.getCuentaSueldosDocente());
                        legajoCodigoImputacion.setCuentaAportes(codigoImputacion.getCuentaAportesDocente());
                    } else {
                        legajoCodigoImputacion.setCuentaSueldos(codigoImputacion.getCuentaSueldosNoDocente());
                        legajoCodigoImputacion.setCuentaAportes(codigoImputacion.getCuentaAportesNoDocente());
                    }
                    if (legajoCodigoImputacion.getImporte().compareTo(BigDecimal.ZERO) != 0) {
                        legajoCodigoImputacion = createLegajoCodigoImputacionUseCase.createLegajoCodigoImputacion(legajoCodigoImputacion);
                        if (codigoIdRemunerativos.contains(legajoCodigoImputacion.getCodigoId())) {
                            totalRemunerativo = totalRemunerativo.add(legajoCodigoImputacion.getImporte());
                        }
                        if (codigoIdNoRemunerativos.contains(legajoCodigoImputacion.getCodigoId())) {
                            totalNoRemunerativo = totalNoRemunerativo.add(legajoCodigoImputacion.getImporte());
                        }
                    }
                }
            }
            // si el código es docente
            if (codigo.getDocente() == 1 && codigo.getNoDocente() == 0) {
                for (Proporcion proporcion : proporcionesDocente.values()) {
                    String key = proporcion.getDependenciaId() + "." + proporcion.getFacultadId() + "."
                            + proporcion.getGeograficaId() + "." + item.getCodigoId();
                    if (!codigoImputaciones.containsKey(key)) {
                        um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion imputacion = createCodigoImputacionUseCase.createCodigoImputacion(
                                new um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion(null, proporcion.getDependenciaId(), proporcion.getFacultadId(),
                                        proporcion.getGeograficaId(), item.getCodigoId(), null, null, null, null));
                        codigoImputaciones.put(key, updateCodigoImputacionUseCase.updateCodigoImputacion(imputacion.getCodigoImputacionId(),
                                new um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion(imputacion.getCodigoImputacionId(), imputacion.getDependenciaId(),
                                        imputacion.getFacultadId(), imputacion.getGeograficaId(),
                                        imputacion.getCodigoId(), new BigDecimal(imputacion.getCodigoImputacionId()),
                                        new BigDecimal(imputacion.getCodigoImputacionId()),
                                        new BigDecimal(imputacion.getCodigoImputacionId()),
                                        new BigDecimal(imputacion.getCodigoImputacionId()))).orElseThrow());

                    }

                    um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion codigoImputacion = codigoImputaciones.get(key);

                    um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion legajoCodigoImputacion = new um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion(null, item.getLegajoId(),
                            item.getAnho(), item.getMes(), proporcion.getDependenciaId(), proporcion.getFacultadId(),
                            proporcion.getGeograficaId(), item.getCodigoId(),
                            codigoImputacion.getCuentaSueldosDocente(),
                            item.getImporte().multiply(proporcion.getPorcentaje()).setScale(2, RoundingMode.HALF_UP),
                            codigoImputacion.getCuentaAportesDocente());
                    if (legajoCodigoImputacion.getImporte().compareTo(BigDecimal.ZERO) != 0) {
                        legajoCodigoImputacion = createLegajoCodigoImputacionUseCase.createLegajoCodigoImputacion(legajoCodigoImputacion);
                        if (codigoIdRemunerativos.contains(legajoCodigoImputacion.getCodigoId())) {
                            totalRemunerativo = totalRemunerativo.add(legajoCodigoImputacion.getImporte());
                        }
                        if (codigoIdNoRemunerativos.contains(legajoCodigoImputacion.getCodigoId())) {
                            totalNoRemunerativo = totalNoRemunerativo.add(legajoCodigoImputacion.getImporte());
                        }
                    }
                }
            }
            // si el código es no docente
            if (codigo.getDocente() == 0 && codigo.getNoDocente() == 1) {
                for (Proporcion proporcion : proporcionesAdministrativo.values()) {
                    String key = proporcion.getDependenciaId() + "." + proporcion.getFacultadId() + "."
                            + proporcion.getGeograficaId() + "." + item.getCodigoId();
                    if (!codigoImputaciones.containsKey(key)) {
                        um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion imputacion = createCodigoImputacionUseCase.createCodigoImputacion(
                                new um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion(null, proporcion.getDependenciaId(), proporcion.getFacultadId(),
                                        proporcion.getGeograficaId(), item.getCodigoId(), null, null, null, null));
                        codigoImputaciones.put(key, updateCodigoImputacionUseCase.updateCodigoImputacion(imputacion.getCodigoImputacionId(),
                                new um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion(imputacion.getCodigoImputacionId(), imputacion.getDependenciaId(),
                                        imputacion.getFacultadId(), imputacion.getGeograficaId(),
                                        imputacion.getCodigoId(), new BigDecimal(imputacion.getCodigoImputacionId()),
                                        new BigDecimal(imputacion.getCodigoImputacionId()),
                                        new BigDecimal(imputacion.getCodigoImputacionId()),
                                        new BigDecimal(imputacion.getCodigoImputacionId()))).orElseThrow());

                    }

                    um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.model.CodigoImputacion codigoImputacion = codigoImputaciones.get(key);

                    um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion legajoCodigoImputacion = new um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion(null, item.getLegajoId(),
                            item.getAnho(), item.getMes(), proporcion.getDependenciaId(), proporcion.getFacultadId(),
                            proporcion.getGeograficaId(), item.getCodigoId(),
                            codigoImputacion.getCuentaSueldosNoDocente(),
                            item.getImporte().multiply(proporcion.getPorcentaje()).setScale(2, RoundingMode.HALF_UP),
                            codigoImputacion.getCuentaAportesNoDocente());
                    if (legajoCodigoImputacion.getImporte().compareTo(BigDecimal.ZERO) != 0) {
                        legajoCodigoImputacion = createLegajoCodigoImputacionUseCase.createLegajoCodigoImputacion(legajoCodigoImputacion);
                        if (codigoIdRemunerativos.contains(legajoCodigoImputacion.getCodigoId())) {
                            totalRemunerativo = totalRemunerativo.add(legajoCodigoImputacion.getImporte());
                        }
                        if (codigoIdNoRemunerativos.contains(legajoCodigoImputacion.getCodigoId())) {
                            totalNoRemunerativo = totalNoRemunerativo.add(legajoCodigoImputacion.getImporte());
                        }
                    }
                }
            }
        }

        if (totalRemunerativo.add(totalNoRemunerativo).subtract(liquidacion.getTotalRemunerativo())
                .subtract(liquidacion.getTotalNoRemunerativo()).compareTo(BigDecimal.ONE) > 0) {
            Long legajoContabilidadId = getLegajoContabilidadByUniqueUseCase
                    .getLegajoContabilidadByUnique(liquidacion.getLegajoId(), liquidacion.getAnho(), liquidacion.getMes())
                    .map(lc -> lc.getLegajoContabilidadId()).orElse(null);
            createLegajoContabilidadUseCase.createLegajoContabilidad(um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.domain.model.LegajoContabilidad.builder()
                    .legajoContabilidadId(legajoContabilidadId)
                    .legajoId(liquidacion.getLegajoId())
                    .anho(liquidacion.getAnho())
                    .mes(liquidacion.getMes())
                    .diferencia((byte) 1)
                    .remunerativo(totalRemunerativo)
                    .noRemunerativo(totalNoRemunerativo)
                    .build());
        }

    }

    @Transactional
    public void deleteAllByLegajo(Long legajoId, Integer anho, Integer mes) {
        deleteLegajoCargoClaseImputacionesByLegajoUseCase.deleteLegajoCargoClaseImputacionesByLegajo(legajoId, anho, mes);
        deleteLegajoCategoriaImputacionesByLegajoUseCase.deleteLegajoCategoriaImputacionesByLegajo(legajoId, anho, mes);
        deleteLegajoCodigoImputacionesByLegajoUseCase.deleteLegajoCodigoImputacionesByLegajo(legajoId, anho, mes);
    }

    @Transactional
    public void deleteAllByPeriodo(Integer anho, Integer mes) {
        deleteLegajoCargoClaseImputacionesByPeriodoUseCase.deleteLegajoCargoClaseImputacionesByPeriodo(anho, mes);
        deleteLegajoCategoriaImputacionesByPeriodoUseCase.deleteLegajoCategoriaImputacionesByPeriodo(anho, mes);
        deleteLegajoCodigoImputacionesByPeriodoUseCase.deleteLegajoCodigoImputacionesByPeriodo(anho, mes);
    }

    public ImputacionIndividualResponse getImputacionIndividual(Long legajoId, Integer anho, Integer mes) {
        List<um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.model.LegajoCategoriaImputacion> categoriaImputaciones = findLegajoCategoriaImputacionesByLegajoUseCase.findLegajoCategoriaImputacionesByLegajo(legajoId, anho, mes);
        List<um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.model.LegajoCargoClaseImputacion> cargoClaseImputaciones = findLegajoCargoClaseImputacionesByLegajoUseCase.findLegajoCargoClaseImputacionesByLegajo(legajoId, anho, mes);
        List<um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion> codigoImputaciones = findLegajoCodigoImputacionesByLegajoUseCase.findLegajoCodigoImputacionesByLegajo(legajoId, anho, mes);

        Map<Integer, String> categoriasMap = getAllCategoriasUseCase.getAllCategorias().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria::getCategoriaId, um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria::getNombre, (k1, k2) -> k1));
        Map<Long, String> cargoClasesMap = cargoClaseUseCase.findAll().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase::getCargoClaseId, um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase::getNombre, (k1, k2) -> k1));
        Map<Integer, String> codigosMap = getAllCodigosUseCase.getAllCodigos().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo::getCodigoId, um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo::getNombre, (k1, k2) -> k1));
        Map<Integer, String> facultadesMap = getAllFacultadesUseCase.getAll().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.facultad.domain.model.Facultad::getFacultadId, um.haberes.core.hexagonal.facultad.domain.model.Facultad::getNombre, (k1, k2) -> k1));
        Map<Integer, String> geograficasMap = getAllGeograficasUseCase.getAllGeograficas().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.geografica.domain.model.Geografica::getGeograficaId, um.haberes.core.hexagonal.geografica.domain.model.Geografica::getNombre, (k1, k2) -> k1));
        Map<Integer, String> dependenciasMap = getAllDependenciasUseCase.getAllDependencias().stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia::getDependenciaId, d -> (d.getAcronimo() != null && !d.getAcronimo().isBlank()) ? d.getAcronimo() : d.getNombre(), (k1, k2) -> k1));

        List<Integer> codigoIdRemunerativos = getCodigoGrupoUseCase.findAllByRemunerativo((byte) 1).stream()
                .map(um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo::getCodigoId).toList();

        BigDecimal totalCargosBasico = BigDecimal.ZERO;
        BigDecimal totalCargosAntiguedad = BigDecimal.ZERO;
        List<CargoImputacionDto> cargosDto = new java.util.ArrayList<>();
        for (um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.model.LegajoCategoriaImputacion item : categoriaImputaciones) {
            BigDecimal basico = item.getBasico() != null ? item.getBasico() : BigDecimal.ZERO;
            BigDecimal antiguedad = item.getAntiguedad() != null ? item.getAntiguedad() : BigDecimal.ZERO;
            totalCargosBasico = totalCargosBasico.add(basico);
            totalCargosAntiguedad = totalCargosAntiguedad.add(antiguedad);

            cargosDto.add(CargoImputacionDto.builder()
                    .categoriaId(item.getCategoriaId())
                    .categoriaNombre(categoriasMap.getOrDefault(item.getCategoriaId(), ""))
                    .dependenciaId(item.getDependenciaId())
                    .dependenciaAcronimo(dependenciasMap.getOrDefault(item.getDependenciaId(), ""))
                    .facultadId(item.getFacultadId())
                    .facultadNombre(facultadesMap.getOrDefault(item.getFacultadId(), ""))
                    .geograficaId(item.getGeograficaId())
                    .geograficaNombre(geograficasMap.getOrDefault(item.getGeograficaId(), ""))
                    .basico(basico)
                    .antiguedad(antiguedad)
                    .cuentaSueldos(item.getCuentaSueldos())
                    .build());
        }

        BigDecimal totalClasesBasico = BigDecimal.ZERO;
        BigDecimal totalClasesAntiguedad = BigDecimal.ZERO;
        List<CargoClaseImputacionDto> cargosClaseDto = new java.util.ArrayList<>();
        for (um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.model.LegajoCargoClaseImputacion item : cargoClaseImputaciones) {
            BigDecimal basico = item.getBasico() != null ? item.getBasico() : BigDecimal.ZERO;
            BigDecimal antiguedad = item.getAntiguedad() != null ? item.getAntiguedad() : BigDecimal.ZERO;
            totalClasesBasico = totalClasesBasico.add(basico);
            totalClasesAntiguedad = totalClasesAntiguedad.add(antiguedad);

            cargosClaseDto.add(CargoClaseImputacionDto.builder()
                    .cargoClaseId(item.getCargoClaseId())
                    .cargoClaseNombre(cargoClasesMap.getOrDefault(item.getCargoClaseId(), ""))
                    .dependenciaId(item.getDependenciaId())
                    .dependenciaAcronimo(dependenciasMap.getOrDefault(item.getDependenciaId(), ""))
                    .facultadId(item.getFacultadId())
                    .facultadNombre(facultadesMap.getOrDefault(item.getFacultadId(), ""))
                    .geograficaId(item.getGeograficaId())
                    .geograficaNombre(geograficasMap.getOrDefault(item.getGeograficaId(), ""))
                    .basico(basico)
                    .antiguedad(antiguedad)
                    .cuentaSueldos(item.getCuentaSueldos())
                    .build());
        }

        BigDecimal totalCodigosImporte = BigDecimal.ZERO;
        BigDecimal totalCodigosRemunerativo = BigDecimal.ZERO;
        BigDecimal totalCodigosNoRemunerativo = BigDecimal.ZERO;
        List<CodigoImputacionDetalleDto> codigosDto = new java.util.ArrayList<>();
        for (um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion item : codigoImputaciones) {
            BigDecimal importe = item.getImporte() != null ? item.getImporte() : BigDecimal.ZERO;
            totalCodigosImporte = totalCodigosImporte.add(importe);
            boolean esRemunerativo = codigoIdRemunerativos.contains(item.getCodigoId());
            if (esRemunerativo) {
                totalCodigosRemunerativo = totalCodigosRemunerativo.add(importe);
            } else {
                totalCodigosNoRemunerativo = totalCodigosNoRemunerativo.add(importe);
            }

            codigosDto.add(CodigoImputacionDetalleDto.builder()
                    .codigoId(item.getCodigoId())
                    .codigoNombre(codigosMap.getOrDefault(item.getCodigoId(), ""))
                    .dependenciaId(item.getDependenciaId())
                    .dependenciaAcronimo(dependenciasMap.getOrDefault(item.getDependenciaId(), ""))
                    .facultadId(item.getFacultadId())
                    .facultadNombre(facultadesMap.getOrDefault(item.getFacultadId(), ""))
                    .geograficaId(item.getGeograficaId())
                    .geograficaNombre(geograficasMap.getOrDefault(item.getGeograficaId(), ""))
                    .importe(importe)
                    .cuentaSueldos(item.getCuentaSueldos())
                    .remunerativo(esRemunerativo)
                    .build());
        }

        BigDecimal totalBruto = totalCargosBasico
                .add(totalCargosAntiguedad)
                .add(totalClasesBasico)
                .add(totalClasesAntiguedad)
                .add(totalCodigosRemunerativo);

        BigDecimal totalNoRemunerativo = totalCodigosNoRemunerativo;

        TotalesImputacionDto totalesDto = TotalesImputacionDto.builder()
                .totalCargosBasico(totalCargosBasico)
                .totalCargosAntiguedad(totalCargosAntiguedad)
                .totalClasesBasico(totalClasesBasico)
                .totalClasesAntiguedad(totalClasesAntiguedad)
                .totalCodigosImporte(totalCodigosImporte)
                .totalBruto(totalBruto)
                .totalNoRemunerativo(totalNoRemunerativo)
                .build();

        Byte diferencia = getLegajoContabilidadByUniqueUseCase.getLegajoContabilidadByUnique(legajoId, anho, mes)
                .map(lc -> lc.getDiferencia()).orElse((byte) 0);

        return ImputacionIndividualResponse.builder()
                .legajoId(legajoId)
                .anho(anho)
                .mes(mes)
                .cargos(cargosDto)
                .cargosClase(cargosClaseDto)
                .codigos(codigosDto)
                .totales(totalesDto)
                .diferencia(diferencia)
                .build();
    }

    public List<um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento> findAllByAsiento(
            OffsetDateTime fechaContable, Integer ordenContable) {
        return getCuentaMovimientosExternosUseCase.findAllByAsiento(fechaContable, ordenContable);
    }

}
