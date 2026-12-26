package um.haberes.core.hexagonal.cursos.curso_cargo_novedad.infrastructure.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.CreateCursoCargoUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.DeleteCursoCargoByUniqueUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetCursoCargoByUniqueUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.UpdateCursoCargoUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo_novedad.application.service.CursoCargoNovedadService;
import um.haberes.core.hexagonal.cursos.curso_cargo_novedad.domain.model.CursoCargoNovedad;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.in.DesignacionToolUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.LegajoControlQueryUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.ManageLegajoControlUseCase;

@Service
@Slf4j
@RequiredArgsConstructor
public class CursoCargoNovedadToolService {
    private final CursoCargoNovedadService novedadService;
    private final GetCursoCargoByUniqueUseCase getCursoCargoByUniqueUseCase;
    private final CreateCursoCargoUseCase createCursoCargoUseCase;
    private final UpdateCursoCargoUseCase updateCursoCargoUseCase;
    private final DeleteCursoCargoByUniqueUseCase deleteCursoCargoByUniqueUseCase;
    private final LegajoControlQueryUseCase legajoControlQueryUseCase;
    private final ManageLegajoControlUseCase manageLegajoControlUseCase;
    private final DesignacionToolUseCase designacionToolService;

    @Transactional
    public void autorizar(Long cursoCargoNovedadId, String respuesta) {
        CursoCargoNovedad referencia = novedadService.findByCursoCargoNovedadId(cursoCargoNovedadId);
        log.debug("Autorizando novedades -> legajoId={} cursoId={} periodo={}/{}",
                referencia.getLegajoId(), referencia.getCursoId(), referencia.getMes(), referencia.getAnho());
        for (CursoCargoNovedad novedad : novedadService.findAllPendientesLegajo(referencia.getLegajoId(),
                referencia.getCursoId(), referencia.getAnho(), referencia.getMes())) {
            novedad.setAutorizado((byte) 1);
            novedad.setRespuesta(respuesta);
            novedad = novedadService.update(novedad, novedad.getCursoCargoNovedadId());
            marcarNoFusionado(novedad.getLegajoId(), novedad.getAnho(), novedad.getMes());
            if (novedad.getBaja() == 1) eliminarCargo(novedad);
            if (novedad.getCambio() == 1) aplicarCambio(novedad);
            if (novedad.getAlta() == 1) crearCargo(novedad);
            designacionToolService.depurarFusionByLegajo(novedad.getLegajoId(), novedad.getAnho(), novedad.getMes());
        }
    }

    @Transactional
    public void rechazar(Long cursoCargoNovedadId, String respuesta) {
        CursoCargoNovedad referencia = novedadService.findByCursoCargoNovedadId(cursoCargoNovedadId);
        log.debug("Rechazando novedades -> legajoId={} cursoId={} periodo={}/{}",
                referencia.getLegajoId(), referencia.getCursoId(), referencia.getMes(), referencia.getAnho());
        for (CursoCargoNovedad novedad : novedadService.findAllPendientesLegajo(referencia.getLegajoId(),
                referencia.getCursoId(), referencia.getAnho(), referencia.getMes())) {
            novedad.setRechazado((byte) 1);
            novedad.setRespuesta(respuesta);
            novedadService.update(novedad, novedad.getCursoCargoNovedadId());
        }
    }

    @Transactional
    public void anular(Long cursoCargoNovedadId) {
        CursoCargoNovedad referencia = novedadService.findByCursoCargoNovedadId(cursoCargoNovedadId);
        log.debug("Anulando novedades -> legajoId={} cursoId={} periodo={}/{}",
                referencia.getLegajoId(), referencia.getCursoId(), referencia.getMes(), referencia.getAnho());
        if (referencia.getAutorizado() == 1) {
            for (CursoCargoNovedad novedad : novedadService.findAllAutorizadosLegajo(referencia.getLegajoId(),
                    referencia.getCursoId(), referencia.getAnho(), referencia.getMes())) {
                novedad.setAutorizado((byte) 0);
                novedad.setRespuesta("");
                novedadService.update(novedad, novedad.getCursoCargoNovedadId());
                if (novedad.getAlta() == 1) eliminarCargo(novedad);
                if (novedad.getCambio() == 1) revertirCambio(novedad);
                if (novedad.getBaja() == 1) crearCargo(novedad);
            }
        }
        if (referencia.getRechazado() == 1) {
            for (CursoCargoNovedad novedad : novedadService.findAllRechazadosLegajo(referencia.getLegajoId(),
                    referencia.getCursoId(), referencia.getAnho(), referencia.getMes())) {
                novedad.setRechazado((byte) 0);
                novedad.setRespuesta("");
                novedadService.update(novedad, novedad.getCursoCargoNovedadId());
            }
        }
    }

    private void crearCargo(CursoCargoNovedad novedad) {
        var existente = getCursoCargoByUniqueUseCase.getCursoCargoByUnique(novedad.getCursoId(), novedad.getAnho(),
                novedad.getMes(), novedad.getCargoTipoId(), novedad.getLegajoId());
        if (existente.isPresent()) {
            var cursoCargo = existente.get();
            log.debug("El cargo ya existe, se ajusta -> {}", cursoCargo.getCursoCargoId());
            cursoCargo.setHorasSemanales(novedad.getHorasSemanales());
            cursoCargo.setDesarraigo(novedad.getDesarraigo());
            cursoCargo.setCursoCargoNovedadId(novedad.getCursoCargoNovedadId());
            updateCursoCargoUseCase.updateCursoCargo(cursoCargo.getCursoCargoId(), cursoCargo);
            return;
        }
        log.debug("Alta de cargo nuevo");
        var cursoCargo = um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo.builder()
                .cursoId(novedad.getCursoId()).anho(novedad.getAnho()).mes(novedad.getMes())
                .cargoTipoId(novedad.getCargoTipoId()).legajoId(novedad.getLegajoId())
                .horasSemanales(novedad.getHorasSemanales()).desarraigo(novedad.getDesarraigo())
                .cursoCargoNovedadId(novedad.getCursoCargoNovedadId()).build();
        createCursoCargoUseCase.createCursoCargo(cursoCargo);
    }

    private void aplicarCambio(CursoCargoNovedad novedad) {
        var existente = getCursoCargoByUniqueUseCase.getCursoCargoByUnique(novedad.getCursoId(), novedad.getAnho(),
                novedad.getMes(), novedad.getCargoTipoId(), novedad.getLegajoId());
        if (existente.isEmpty()) {
            log.warn("No se pudo aplicar el cambio de la novedad {}: cargo inexistente",
                    novedad.getCursoCargoNovedadId());
            return;
        }
        var cursoCargo = existente.get();
        cursoCargo.setDesarraigo(novedad.getDesarraigo());
        cursoCargo.setHorasSemanales(novedad.getHorasSemanales());
        updateCursoCargoUseCase.updateCursoCargo(cursoCargo.getCursoCargoId(), cursoCargo);
    }

    private void revertirCambio(CursoCargoNovedad novedad) {
        var existente = getCursoCargoByUniqueUseCase.getCursoCargoByUnique(novedad.getCursoId(), novedad.getAnho(),
                novedad.getMes(), novedad.getCargoTipoId(), novedad.getLegajoId());
        if (existente.isEmpty()) {
            log.warn("No se pudo revertir el cambio de la novedad {}: cargo inexistente",
                    novedad.getCursoCargoNovedadId());
            return;
        }
        var cursoCargo = existente.get();
        byte desarraigo = cursoCargo.getDesarraigo() == null ? 0 : cursoCargo.getDesarraigo();
        cursoCargo.setDesarraigo((byte) (1 - desarraigo));
        updateCursoCargoUseCase.updateCursoCargo(cursoCargo.getCursoCargoId(), cursoCargo);
    }

    private void eliminarCargo(CursoCargoNovedad novedad) {
        deleteCursoCargoByUniqueUseCase.deleteCursoCargoByUnique(novedad.getCursoId(), novedad.getAnho(),
                novedad.getMes(), novedad.getCargoTipoId(), novedad.getLegajoId());
    }

    private void marcarNoFusionado(Long legajoId, Integer anho, Integer mes) {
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
