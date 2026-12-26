/**
 *
 */
package um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetIndiceAntiguedadUseCase;
import um.haberes.core.hexagonal.liquidaciones.designacion.application.exception.DesignacionException;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.model.Designacion;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.in.GetDesignacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.LegajoControlQueryUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.ManageLegajoControlUseCase;
import um.haberes.core.util.Periodo;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByLegajoAndNivelIdsUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.UpdateCursoCargoUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByLegajoUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByCursoUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.SaveAllCursoCargosUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByPeriodoUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByLegajoDesarraigoUseCase;
import um.haberes.core.hexagonal.cursos.curso.domain.ports.in.GetCursosByCursoIdsUseCase;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.ports.in.DeleteCursoFusionsByLegajoUseCase;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.ports.in.DeleteCursoFusionsByLegajosUseCase;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.ports.in.GetCursoFusionsByPeriodoUseCase;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.ports.in.SaveAllCursoFusionsUseCase;
import um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.ports.in.GetAllCursoDesarraigosByLegajoUseCase;
import um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.ports.in.SaveAllCursoDesarraigosUseCase;
import um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.ports.in.GetCursoDesarraigoByUniqueUseCase;
import um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.ports.in.DeleteCursoDesarraigoByIdUseCase;
import um.haberes.core.hexagonal.cursos.designacion_tipo.domain.ports.in.FindDesignacionTipoByHorasSemanalesUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.in.DesignacionToolUseCase;

/**
 * @author daniel
 *
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DesignacionToolService implements DesignacionToolUseCase {

    static final List<Integer> excepcionales = List.of(3, 5);

    static final Integer const_Simple = 1;
    static final Integer const_Intermedia = 2;
    static final Integer const_Especial = 3;
    static final Integer const_Extraordinaria = 4;

    static final Integer const_Nivel_Grado = 1;
    static final Integer const_Nivel_Secundario = 2;
    static final Integer const_Nivel_Tecnicatura = 3;

    private final GetAllCursoCargosByLegajoAndNivelIdsUseCase getAllCursoCargosByLegajoAndNivelIdsUseCase;
    private final UpdateCursoCargoUseCase updateCursoCargoUseCase;
    private final GetAllCursoCargosByLegajoUseCase getAllCursoCargosByLegajoUseCase;
    private final GetAllCursoCargosByCursoUseCase getAllCursoCargosByCursoUseCase;
    private final SaveAllCursoCargosUseCase saveAllCursoCargosUseCase;
    private final GetAllCursoCargosByPeriodoUseCase getAllCursoCargosByPeriodoUseCase;
    private final GetAllCursoCargosByLegajoDesarraigoUseCase getAllCursoCargosByLegajoDesarraigoUseCase;
    private final FindDesignacionTipoByHorasSemanalesUseCase findDesignacionTipoByHorasSemanalesUseCase;
    private final GetCursosByCursoIdsUseCase getCursosByCursoIdsUseCase;
    private final DeleteCursoFusionsByLegajoUseCase deleteCursoFusionsByLegajoUseCase;
    private final DeleteCursoFusionsByLegajosUseCase deleteCursoFusionsByLegajosUseCase;
    private final GetCursoFusionsByPeriodoUseCase getCursoFusionsByPeriodoUseCase;
    private final SaveAllCursoFusionsUseCase saveAllCursoFusionsUseCase;
    private final GetAllCursoDesarraigosByLegajoUseCase getAllCursoDesarraigosByLegajoUseCase;
    private final SaveAllCursoDesarraigosUseCase saveAllCursoDesarraigosUseCase;
    private final GetCursoDesarraigoByUniqueUseCase getCursoDesarraigoByUniqueUseCase;
    private final DeleteCursoDesarraigoByIdUseCase deleteCursoDesarraigoByIdUseCase;
    private final GetPersonaByLegajoUseCase getPersonaByLegajoUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    private final GetDesignacionUseCase getDesignacionUseCase;
    private final LegajoControlQueryUseCase legajoControlQueryUseCase;
    private final ManageLegajoControlUseCase manageLegajoControlUseCase;
    private final GetIndiceAntiguedadUseCase getIndiceAntiguedadUseCase;

    @Transactional
    public void convertirGradoByLegajo(Long legajoId, Integer anho, Integer mes, Boolean aplicaExcepcion) {
        log.debug("Convertir Grado By Legajo");
        List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursoCargos = redesignarGradoByLegajo(legajoId, anho, mes, aplicaExcepcion);
        fusionarGradoByLegajo(legajoId, anho, mes, cursoCargos, aplicaExcepcion);
        desarraigoGradoByLegajo(legajoId, anho, mes);
    }

    /**
     * Proceso completo de re-fusión de un legajo para un período.
     * Absorbe la secuencia que el cliente legacy ejecutaba en cuatro pasos
     * (reset de legajo_control + fusionar + recalcular desarraigo):
     * el flag "forzar" habilita la re-fusión de un legajo ya fusionado.
     */
    @Transactional
    public void fusionarCompletoByLegajo(Long legajoId, Integer anho, Integer mes, boolean forzar,
                                         Boolean aplicaExcepcion) {
        log.debug("Fusionar Completo By Legajo -> legajoId={} periodo={}/{} forzar={}", legajoId, mes, anho, forzar);
        if (forzar) {
            var legajoControl = legajoControlQueryUseCase.findOptionalByUnique(legajoId, anho, mes)
                    .orElseGet(() -> {
                        var nuevo = new um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl();
                        nuevo.setLegajoId(legajoId);
                        nuevo.setAnho(anho);
                        nuevo.setMes(mes);
                        return nuevo;
                    });
            legajoControl.setFusionado((byte) 0);
            manageLegajoControlUseCase.save(legajoControl);
        }
        fusionarGradoByLegajo(legajoId, anho, mes, null, aplicaExcepcion);
        desarraigoGradoByLegajo(legajoId, anho, mes);
    }

    /**
     * Elimina las designaciones fusionadas de un legajo cuando ya no le quedan
     * cursos cargo en el período (equivalente a depuraFusion del cliente legacy).
     */
    @Transactional
    public void depurarFusionByLegajo(Long legajoId, Integer anho, Integer mes) {
        if (getAllCursoCargosByLegajoUseCase.getAllCursoCargosByLegajo(legajoId, anho, mes).isEmpty()) {
            log.debug("Depurando fusion sin cursos cargo -> legajoId={} periodo={}/{}", legajoId, mes, anho);
            deleteCursoFusionsByLegajoUseCase.deleteCursoFusionsByLegajo(legajoId, anho, mes);
        }
    }

    /**
     * Marca como no fusionados todos los legajos con cargos en el curso, para que
     * la próxima fusión tome los cambios del curso. Reemplaza el recorrido que el
     * cliente legacy hacía cargo por cargo.
     */
    @Transactional
    public void invalidarFusionByCurso(Long cursoId, Integer anho, Integer mes) {
        List<Long> legajos = getAllCursoCargosByCursoUseCase.getAllCursoCargosByCurso(cursoId, anho, mes).stream()
                .map(um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo::getLegajoId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        log.debug("Invalidando fusion del curso {} periodo {}/{} -> {} legajos", cursoId, mes, anho, legajos.size());
        for (Long legajoId : legajos) {
            var legajoControl = legajoControlQueryUseCase.findOptionalByUnique(legajoId, anho, mes)
                    .orElseGet(() -> {
                        var nuevo = new um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl();
                        nuevo.setLegajoId(legajoId);
                        nuevo.setAnho(anho);
                        nuevo.setMes(mes);
                        return nuevo;
                    });
            legajoControl.setFusionado((byte) 0);
            manageLegajoControlUseCase.save(legajoControl);
        }
    }

    @Transactional
    public List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> redesignarGradoByLegajo(Long legajoId, Integer anho, Integer mes, Boolean aplicaExcepcion) {
        log.debug("Redesignar Grado By Legajo");
        Integer[] nivelIds = {const_Nivel_Grado, const_Nivel_Tecnicatura};
        List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursoCargos = getAllCursoCargosByLegajoAndNivelIdsUseCase.getAllCursoCargosByLegajoAndNivelIds(legajoId, anho, mes, Arrays.asList(nivelIds));
        log.debug("Start CursoCargos -> {}", cursoCargos);
        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursoCargos) {
            um.haberes.core.hexagonal.cursos.designacion_tipo.domain.model.DesignacionTipo designacionTipo = findDesignacionTipoByHorasSemanalesUseCase
                    .findDesignacionTipoByHorasSemanales(cursoCargo.getHorasSemanales()).orElseThrow();
            var curso = cursoCargo.getCurso();

            cursoCargo.setDesignacionTipoId(designacionTipo.getDesignacionTipoId());
            cursoCargo.setCategoriaId(calcularCategoriaId(curso.getFacultadId(), cursoCargo.getDesignacionTipoId(),
                    cursoCargo.getCargoTipoId(), curso.getAnual(), (byte) (curso.getSemestre1() | curso.getSemestre2()),
                    aplicaExcepcion));
            if (cursoCargo.getCategoriaId() != null) {
                cursoCargo = updateCursoCargoUseCase.updateCursoCargo(cursoCargo.getCursoCargoId(), cursoCargo).orElseThrow();
            } else {
                var facultad = cursoCargo.getCurso().getFacultad();
                var cargoTipo = cursoCargo.getCargoTipo();
                String periodo = "";
                if (curso.getAnual() == 1)
                    periodo = "anual";
                if (curso.getSemestre1() == 1 || curso.getSemestre2() == 1)
                    periodo = "semestral";
                log.debug("ERROR: " + facultad.getNombre() + " - " + designacionTipo.getNombre() + " - "
                        + cargoTipo.getNombre() + " - " + periodo);
            }
        }
        return cursoCargos;
    }

    @Transactional
    public void fusionarGradoByLegajo(Long legajoId, Integer anho, Integer mes, List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursoCargos,
                                      Boolean aplicaExcepcion) {
        Integer[] nivelIds = {const_Nivel_Grado, const_Nivel_Tecnicatura};
        log.debug("Fusionar Grado By Legajo");
        var legajoControl = legajoControlQueryUseCase.findOptionalByUnique(legajoId, anho, mes)
                .orElseGet(() -> new um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl());
        if (legajoControl.getFusionado() == 1)
            return;
        log.debug("{}", legajoControl);

        if (cursoCargos == null) {
            cursoCargos = getAllCursoCargosByLegajoAndNivelIdsUseCase.getAllCursoCargosByLegajoAndNivelIds(legajoId, anho, mes, Arrays.asList(nivelIds));
        }
        log.debug("CursoCargos -> {}", cursoCargos);

        // Delete all cursoFusion by legajo_id and month
        deleteCursoFusionsByLegajoUseCase.deleteCursoFusionsByLegajo(legajoId, anho, mes);

        // Toma las facultades de acuerdo a los cargos
        for (var facultad : cursoCargos.stream().map(cursoCargo -> cursoCargo.getCurso().getFacultad())
                .collect(Collectors.toMap(f -> f.getFacultadId(), Function.identity(),
                        (facultad, replacement) -> facultad))
                .values().stream().toList()) {
            log.debug("Fusionar Grado Facultad -> {}", facultad);
            // Toma las sedes de acuerdo a los cargos
            for (var geografica : cursoCargos.stream()
                    .filter(cursoCargo -> cursoCargo.getCurso().getFacultadId() == facultad.getFacultadId())
                    .map(cursoCargo -> cursoCargo.getCurso().getGeografica())
                    .collect(Collectors.toMap(g -> g.getGeograficaId(), Function.identity(),
                            (geografica, replacement) -> geografica))
                    .values().stream().toList()) {
//				cursoFusionService.deleteAllByLegajoIdAndAnhoAndMesAndFacultadIdAndGeograficaId(legajoId, anho, mes,
//						facultad.getFacultadId(), geografica.getGeograficaId());
                log.debug("Fusionar Grado Geografica -> {}", geografica);
                // Toma los cargos de acuerdo a facultad y sede
                for (var cargoTipo : cursoCargos.stream()
                        .filter(cursoCargo -> cursoCargo.getCurso().getFacultadId() == facultad.getFacultadId()
                                && cursoCargo.getCurso().getGeograficaId() == geografica.getGeograficaId())
                        .map(um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo::getCargoTipo)
                        .collect(Collectors.toMap(c -> c.getCargoTipoId(), Function.identity(),
                                (cargoTipo, replacement) -> cargoTipo))
                        .values().stream().toList()) {
                    log.debug("Fusionar Grado CargoTipoEntity -> {}", cargoTipo);
                    fusionarGradoByFacultad(legajoId, anho, mes, facultad.getFacultadId(), geografica.getGeograficaId(),
                            cargoTipo.getCargoTipoId(),
                            cursoCargos.stream().filter(
                                            cursoCargo -> cursoCargo.getCurso().getFacultadId() == facultad.getFacultadId()
                                                    && cursoCargo.getCurso().getGeograficaId() == geografica.getGeograficaId()
                                                    && cursoCargo.getCargoTipoId() == cargoTipo.getCargoTipoId())
                                    .collect(Collectors.toList()),
                            aplicaExcepcion);
                }
            }
        }
        Long legajoControlId = legajoControlQueryUseCase.findOptionalByUnique(legajoId, anho, mes)
                .map(lc -> lc.getLegajoControlId()).orElse(null);
        legajoControl = um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl.builder().legajoControlId(legajoControlId).legajoId(legajoId).anho(anho)
                .mes(mes).liquidado(legajoControl.getLiquidado()).fusionado((byte) 1).bonoEnviado((byte) 0).build();
        legajoControl = manageLegajoControlUseCase.save(legajoControl);
        log.debug("Fin Fusion");
    }

    @Transactional
    public void fusionarGradoByFacultad(Long legajoId, Integer anho, Integer mes, Integer facultadId,
                                        Integer geograficaId, Integer cargoTipoId, List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursoCargos, Boolean aplicaExcepcion) {
        log.debug("Fusionar Grado por Facultad CursoCargos -> {}", cursoCargos);
        if (!cursoCargos.isEmpty()) {
            fusionarGradoByFacultadAnual(legajoId, anho, mes, facultadId, geograficaId, cargoTipoId, cursoCargos,
                    aplicaExcepcion);

            if (aplicaExcepcion)
                if (excepcionales.contains(facultadId))
                    return;

            fusionarGradoByFacultadSemestral(legajoId, anho, mes, facultadId, geograficaId, cargoTipoId, cursoCargos);
        }
    }

    @Transactional
    public void fusionarGradoByFacultadAnual(Long legajoId, Integer anho, Integer mes, Integer facultadId,
                                             Integer geograficaId, Integer cargoTipoId, List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursoCargos, Boolean aplicaExcepcion) {
        log.debug("Fusionar Grado por Facultad Anual");
        Integer totalSimplesAnual = 0;
        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursoCargos.stream().filter(curso -> curso.getCurso().getAnual() == 1)
                .toList()) {
            totalSimplesAnual += cursoCargo.getDesignacionTipo().getSimples();
        }
        if (aplicaExcepcion) {
            if (excepcionales.contains(facultadId)) {
                for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursoCargos.stream().filter(curso -> curso.getCurso().getSemestre1() == 1)
                        .toList()) {
                    totalSimplesAnual += cursoCargo.getDesignacionTipo().getSimples();
                }
                for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursoCargos.stream().filter(curso -> curso.getCurso().getSemestre2() == 1)
                        .toList()) {
                    totalSimplesAnual += cursoCargo.getDesignacionTipo().getSimples();
                }
            }
        }
        if (totalSimplesAnual == 0)
            return;
        List<Integer> designaciones = this.listOfDesignaciones(totalSimplesAnual);

        List<um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion> fusiones = new ArrayList<>();
        for (Integer designacionTipoId : designaciones) {
            fusiones.add(um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion.builder()
                    .legajoId(legajoId)
                    .anho(anho)
                    .mes(mes)
                    .facultadId(facultadId)
                    .geograficaId(geograficaId)
                    .cargoTipoId(cargoTipoId)
                    .designacionTipoId(designacionTipoId)
                    .anual((byte) 1)
                    .categoriaId(this.calcularCategoriaId(facultadId,
                            designacionTipoId,
                            cargoTipoId,
                            (byte) 1,
                            (byte) 0,
                            aplicaExcepcion))
                    .build());
        }
        fusiones = saveAllCursoFusionsUseCase.saveAllCursoFusions(fusiones);
    }

    @Transactional
    public void fusionarGradoByFacultadSemestral(Long legajoId, Integer anho, Integer mes, Integer facultadId,
                                                 Integer geograficaId, Integer cargoTipoId, List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursoCargos) {
        log.debug("Fusionar Grado por Facultad Semestral");
        Integer totalSimplesSemestre1 = 0;
        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursoCargos.stream().filter(curso -> curso.getCurso().getSemestre1() == 1)
                .toList()) {
            totalSimplesSemestre1 += cursoCargo.getDesignacionTipo().getSimples();
        }
        Integer totalSimplesSemestre2 = 0;
        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursoCargos.stream().filter(curso -> curso.getCurso().getSemestre2() == 1)
                .toList()) {
            totalSimplesSemestre2 += cursoCargo.getDesignacionTipo().getSimples();
        }
        int totalSimplesSemestral = totalSimplesSemestre1 + totalSimplesSemestre2;
        if (totalSimplesSemestral == 0)
            return;

        List<Integer> designaciones = this.listOfDesignaciones(totalSimplesSemestral);

        List<um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion> fusiones = new ArrayList<>();
        for (Integer designacionTipoId : designaciones) {
            fusiones.add(um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion.builder()
                    .legajoId(legajoId)
                    .anho(anho)
                    .mes(mes)
                    .facultadId(facultadId)
                    .geograficaId(geograficaId)
                    .cargoTipoId(cargoTipoId)
                    .designacionTipoId(designacionTipoId)
                    .anual((byte) 0)
                    .categoriaId(this.calcularCategoriaId(facultadId, designacionTipoId, cargoTipoId, (byte) 0, (byte) 1,
                            false))
                    .build());
        }
        fusiones = saveAllCursoFusionsUseCase.saveAllCursoFusions(fusiones);
    }

    @Transactional
    public void desarraigoGradoByLegajo(Long legajoId, Integer anho, Integer mes) {
        // delete CursoDesarraigoEntity that does not exist anymore
        List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursoCargos = getAllCursoCargosByLegajoUseCase.getAllCursoCargosByLegajo(legajoId, anho, mes);
        log.debug("CursoCargos -> {}", cursoCargos);
        List<um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.model.CursoDesarraigo> cursoDesarraigos = getAllCursoDesarraigosByLegajoUseCase.getAllCursoDesarraigosByLegajo(legajoId, anho, mes);
        log.debug("CursoDesarraigos -> {}", cursoDesarraigos);
        for (um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.model.CursoDesarraigo cursoDesarraigo : cursoDesarraigos) {
            cursoDesarraigo.setVersion(-1);
        }
        log.debug("CursoDesarraigos -> {}", cursoDesarraigos);
        Map<String, um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.model.CursoDesarraigo> cursoDesarraigoMap = cursoDesarraigos.stream()
                .collect(Collectors.toMap(
                        curso -> curso.getLegajoId().toString() + "." + curso.getAnho() + "."
                                + curso.getMes().toString() + "." + curso.getCursoId().toString(),
                        cursoDesarraigo -> cursoDesarraigo));
        log.debug("CursoDesarraigoMap -> {}", cursoDesarraigoMap);
        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursoCargos) {
            log.debug("CursoCargoEntity -> {}", cursoCargo);
            String key = cursoCargo.getLegajoId().toString() + "." + cursoCargo.getAnho() + "."
                    + cursoCargo.getMes() + "." + cursoCargo.getCursoId().toString();
            log.debug("key -> {}", key);
            if (cursoDesarraigoMap.containsKey(key)) {
                um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.model.CursoDesarraigo cursoDesarraigo = cursoDesarraigoMap.get(key);
                log.debug("CursoDesarraigoEntity (antes) -> {}", cursoDesarraigo);
                cursoDesarraigo.setVersion(0);
                log.debug("CursoDesarraigoEntity (despues) -> {}", cursoDesarraigo);
            }
        }
        log.debug("CursoDesarraigos -> {}", cursoDesarraigos);
        List<Long> cursoDesarraigoIds = cursoDesarraigos.stream()
                .filter(cursoDesarraigo -> cursoDesarraigo.getVersion() == -1)
                .map(um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.model.CursoDesarraigo::getCursoDesarraigoId).collect(Collectors.toList());
        log.debug("cursoDesarraigoIds -> {}", cursoDesarraigoIds);
        for (Long cursoDesarraigoId : cursoDesarraigoIds) {
            deleteCursoDesarraigoByIdUseCase.deleteCursoDesarraigoById(cursoDesarraigoId);
        }
        cursoDesarraigos = getAllCursoDesarraigosByLegajoUseCase.getAllCursoDesarraigosByLegajo(legajoId, anho, mes);
        log.debug("CursoDesarraigos -> {}", cursoDesarraigos);
        //
        List<BigDecimal> values = indiceAntiguedad(legajoId, anho, mes);
        BigDecimal porcentajeDocente = values.get(0);
        for (um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.model.CursoDesarraigo cursoDesarraigo : cursoDesarraigos) {
            cursoDesarraigo.setVersion(0);
        }
        cursoDesarraigos = saveAllCursoDesarraigosUseCase.saveAllCursoDesarraigos(cursoDesarraigos);
        cursoCargos = getAllCursoCargosByLegajoDesarraigoUseCase.getAllCursoCargosByLegajoDesarraigo(legajoId, anho, mes);
        log.debug("Cursos -> {}", cursoCargos);
        List<Long> ids = cursoCargos.stream().map(um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo::getCursoId).collect(Collectors.toList());
        Map<Long, um.haberes.core.hexagonal.cursos.curso.domain.model.Curso> cursos = getCursosByCursoIdsUseCase.getCursosByCursoIds(ids).stream()
                .collect(Collectors.toMap(um.haberes.core.hexagonal.cursos.curso.domain.model.Curso::getCursoId, curso -> curso));
        um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona = getPersonaByLegajoUseCase.getPersonaByLegajo(legajoId).orElseThrow();
        List<um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.model.CursoDesarraigo> desarraigosNew = new ArrayList<>();
        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : cursoCargos) {
            um.haberes.core.hexagonal.cursos.curso.domain.model.Curso curso = cursos.get(cursoCargo.getCursoId());
            um.haberes.core.hexagonal.cursos.curso.domain.model.GeograficaResumen geografica = curso.getGeografica();
            BigDecimal desarraigo;
            if (persona.getReemplazoDesarraigo() == 1) {
                var geograficaId = geografica.getGeograficaIdReemplazo();
                desarraigo = getGeograficaByIdUseCase.getGeograficaById(geograficaId).orElseThrow().getDesarraigo();
            } else {
                desarraigo = geografica.getDesarraigo();
            }
            if (persona.getMitadDesarraigo() == 1) {
                desarraigo = desarraigo.divide(new BigDecimal(2), 2, RoundingMode.HALF_UP);
            }
            if (curso.getAnual() == 0) {
                desarraigo = desarraigo.divide(new BigDecimal(2), 2, RoundingMode.HALF_UP);
            }
            log.debug("Desarraigo -> {}", desarraigo);
            Long cursoDesarraigoId = getCursoDesarraigoByUniqueUseCase
                    .getCursoDesarraigoByUnique(legajoId, anho, mes, curso.getCursoId())
                    .map(cd -> cd.getCursoDesarraigoId()).orElse(null);
            if (cursoDesarraigoId == null) {
                log.debug("Sin Desarraigo");
            }
            BigDecimal factor = porcentajeDocente.add(BigDecimal.ONE);
            desarraigo = desarraigo.multiply(factor).setScale(0, RoundingMode.DOWN);
            desarraigosNew.add(new um.haberes.core.hexagonal.cursos.curso_desarraigo.domain.model.CursoDesarraigo(cursoDesarraigoId, legajoId, anho, mes, cursoCargo.getCursoId(),
                    curso.getGeograficaId(), desarraigo, 1));
        }
        saveAllCursoDesarraigosUseCase.saveAllCursoDesarraigos(desarraigosNew);
    }

    @Transactional
    public void duplicarByLegajo(Long legajoId, Integer anho, Integer mes) {
        Periodo periodo = Periodo.prevMonth(anho, mes);
        Integer anhoAnterior = periodo.getAnho();
        Integer mesAnterior = periodo.getMes();
        List<um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo> cursoCargos = new ArrayList<>();
        for (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo cursoCargo : getAllCursoCargosByLegajoUseCase.getAllCursoCargosByLegajo(legajoId, anhoAnterior, mesAnterior)) {
            cursoCargos.add(new um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo(null, cursoCargo.getCursoId(), anho, mes, cursoCargo.getCargoTipoId(),
                    legajoId, cursoCargo.getHorasSemanales(), cursoCargo.getHorasTotales(),
                    cursoCargo.getDesignacionTipoId(), cursoCargo.getCategoriaId(), cursoCargo.getDesarraigo(), null,
                    cursoCargo.getCurso(), cursoCargo.getCargoTipo(), cursoCargo.getPersona(),
                    cursoCargo.getDesignacionTipo(), cursoCargo.getCategoria()));
        }
        cursoCargos = saveAllCursoCargosUseCase.saveAllCursoCargos(cursoCargos);
    }

    @Transactional
    public void deleteZombies(Integer anho, Integer mes) {
        // Legajos de fusionados
        List<Long> fusionados = getCursoFusionsByPeriodoUseCase.getCursoFusionsByPeriodo(anho, mes).stream()
                .map(um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion::getLegajoId).distinct().toList();
        // Legajos de cursoCargos
        List<Long> cursoCargos = getAllCursoCargosByPeriodoUseCase.getAllCursoCargosByPeriodo(anho, mes).stream()
                .map(um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo::getLegajoId).distinct().toList();
        // Legajos zombies
        List<Long> zombies = fusionados.stream().filter(legajo -> !cursoCargos.contains(legajo))
                .collect(Collectors.toList());
        deleteCursoFusionsByLegajosUseCase.deleteCursoFusionsByLegajos(zombies, anho, mes);
    }

    public List<BigDecimal> indiceAntiguedad(Long legajoId, Integer anho, Integer mes) {
        return getIndiceAntiguedadUseCase.indiceAntiguedad(legajoId, anho, mes);
    }

    public Integer calcularCategoriaId(Integer facultadId, Integer designacionTipoId, Integer cargoTipoId, Byte anual,
                                       Byte semestral, Boolean aplicaExcepcion) {
        byte anualLocal = 0;
        byte semestralLocal = 0;

        if (aplicaExcepcion)
            if (excepcionales.contains(facultadId))
                anualLocal = 1;
            else {
                if (anual == 1)
                    anualLocal = 1;
                if (semestral == 1)
                    semestralLocal = 1;
            }
        else {
            if (anual == 1)
                anualLocal = 1;
            if (semestral == 1)
                semestralLocal = 1;
        }

        Designacion designacion = null;
        log.debug("DesignacionTipoId={}", designacionTipoId);
        log.debug("CargoTipoId={}", cargoTipoId);
        log.debug("AnualLocal={}", anualLocal);
        log.debug("SemestralLocal={}", semestralLocal);
        try {
            designacion = getDesignacionUseCase.findByDesignacionTipoIdAndCargoTipoIdAndAnualAndSemestral(
                    designacionTipoId, cargoTipoId, anualLocal, semestralLocal);
        } catch (DesignacionException e) {
            return null;
        }
        return designacion.getCategoriaId();
    }

    private List<Integer> listOfDesignaciones(int totalSimples) {
        return switch (totalSimples) {
            case 1 -> List.of(const_Simple);
            case 2 -> List.of(const_Intermedia);
            case 3 -> List.of(const_Especial);
            case 4 -> List.of(const_Especial, const_Simple);
            case 5 -> List.of(const_Especial, const_Intermedia);
            case 6 -> List.of(const_Extraordinaria);
            case 7 -> List.of(const_Extraordinaria, const_Simple);
            case 8 -> List.of(const_Extraordinaria, const_Intermedia);
            case 9 -> List.of(const_Extraordinaria, const_Especial);
            case 10 -> List.of(const_Extraordinaria, const_Especial, const_Simple);
            case 11 -> List.of(const_Extraordinaria, const_Especial, const_Intermedia);
            case 12 -> List.of(const_Extraordinaria, const_Extraordinaria);
            case 13 -> List.of(const_Extraordinaria, const_Extraordinaria, const_Simple);
            case 14 -> List.of(const_Extraordinaria, const_Extraordinaria, const_Intermedia);
            case 15 -> List.of(const_Extraordinaria, const_Extraordinaria, const_Especial);
            default -> null;
        };
    }

}
