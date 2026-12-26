package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByLegajoUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByPeriodoUseCase;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.ports.in.GetCursoFusionsByLegajoUseCase;
import um.haberes.core.hexagonal.etec.asignacion_cargo.domain.ports.in.GetEtecAsignacionCargoUseCase;
import um.haberes.core.hexagonal.etec.control_etec.domain.ports.in.GetControlEtecUseCase;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.in.GetEscalaHoraEtecUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.ports.in.GetCargosDocentesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.ports.in.GetCargosNoDocentesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.ControlGeneracionCargos;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CursoCargoGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CursoFusionGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.EscalaHoraGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.EtecAsignacionGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.NovedadGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.GeneracionCargosDatosPort;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasConPuntosByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesByLegajoAndCodigoUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetAllDependenciasUseCase;

@Component
@RequiredArgsConstructor
public class GeneracionCargosDatosAdapter implements GeneracionCargosDatosPort {

    private final GetCargosDocentesByLegajoUseCase getCargosDocentesUseCase;
    private final GetCargosNoDocentesByLegajoUseCase getCargosNoDocentesUseCase;
    private final GetCursoFusionsByLegajoUseCase getCursoFusionsUseCase;
    private final GetAllCursoCargosByLegajoUseCase getAllCursoCargosByLegajoUseCase;
    private final GetAllCursoCargosByPeriodoUseCase getAllCursoCargosByPeriodoUseCase;
    private final GetNovedadesByLegajoAndCodigoUseCase getNovedadesUseCase;
    private final GetAllDependenciasUseCase getAllDependenciasUseCase;
    private final GetCategoriasConPuntosByPeriodoUseCase getCategoriasUseCase;
    private final GetEtecAsignacionCargoUseCase getEtecAsignacionCargoUseCase;
    private final GetControlByPeriodoUseCase controlService;
    private final GetControlEtecUseCase getControlEtecUseCase;
    private final GetEscalaHoraEtecUseCase getEscalaHoraEtecUseCase;

    @Override
    public ControlGeneracionCargos control(Integer anho, Integer mes) {
        var control = controlService.findByPeriodo(anho, mes);
        return getControlEtecUseCase.findByPeriodo(anho, mes)
                .map(controlEtec -> new ControlGeneracionCargos(
                        control.getModoLiquidacionId() == null ? 0 : control.getModoLiquidacionId(),
                        controlEtec.getValorPuntoEtec(), controlEtec.getMontoFijoCargo(),
                        controlEtec.getHorasReferenciaCargo()))
                .orElseGet(() -> new ControlGeneracionCargos(
                        control.getModoLiquidacionId() == null ? 0 : control.getModoLiquidacionId(),
                        BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
    }

    @Override
    public Map<String, CargoLiquidacion.DependenciaDatos> dependenciasPorSede() {
        Map<String, CargoLiquidacion.DependenciaDatos> result = new LinkedHashMap<>();
        for (var d : getAllDependenciasUseCase.getAllDependencias()) {
            result.putIfAbsent(d.getSedeKey(), dependenciaDatos(d));
        }
        return result;
    }

    @Override
    public List<CargoGeneracion> cargosDocentes(Long legajoId, Integer anho, Integer mes) {
        return getCargosDocentesUseCase.getCargosDocentesByLegajo(legajoId, anho, mes).stream()
                .map(this::cargoGeneracion).toList();
    }

    @Override
    public List<CargoGeneracion> cargosNoDocentes(Long legajoId, Integer anho, Integer mes) {
        return getCargosNoDocentesUseCase.getCargosNoDocentesByLegajo(legajoId, anho, mes).stream()
                .map(this::cargoGeneracion).toList();
    }

    @Override
    public List<CursoFusionGeneracion> cursosFusion(Long legajoId, Integer anho, Integer mes) {
        return getCursoFusionsUseCase.getCursoFusionsByLegajo(legajoId, anho, mes).stream()
                .map(this::cursoFusion).toList();
    }

    @Override
    public List<CursoCargoGeneracion> cursosCargo(Long legajoId, Integer anho, Integer mes) {
        return getAllCursoCargosByLegajoUseCase.getAllCursoCargosByLegajo(legajoId, anho, mes).stream()
                .map(this::cursoCargo).toList();
    }

    @Override
    public List<CursoCargoGeneracion> cursosCargoPeriodo(Integer anho, Integer mes) {
        return getAllCursoCargosByPeriodoUseCase.getAllCursoCargosByPeriodo(anho, mes).stream()
                .map(this::cursoCargo).toList();
    }

    @Override
    public List<NovedadGeneracion> novedades(Long legajoId, Integer anho, Integer mes, Integer codigoId) {
        return getNovedadesUseCase.getNovedadesByLegajoAndCodigo(legajoId, anho, mes, codigoId).stream()
                .map(this::novedad).toList();
    }

    @Override
    public CategoriaLiquidacion categoria(Integer categoriaId, Integer anho, Integer mes) {
        return getCategoriasUseCase.findByCategoriaIdAndPeriodo(categoriaId, anho, mes)
                .map(this::categoria).orElse(null);
    }

    @Override
    public List<CategoriaLiquidacion> categoriasConPuntos(Integer anho, Integer mes) {
        return getCategoriasUseCase.getCategoriasConPuntos(anho, mes).stream().map(this::categoria).toList();
    }

    @Override
    public List<EtecAsignacionGeneracion> asignacionesEtec(Long legajoId, Integer anho, Integer mes) {
        var asignaciones = legajoId == null
                ? getEtecAsignacionCargoUseCase.getVigentesByPeriodo(anho, mes)
                : getEtecAsignacionCargoUseCase.getVigentesByLegajoAndPeriodo(legajoId, anho, mes);
        return asignaciones.stream().map(a -> EtecAsignacionGeneracion.builder()
                .legajoId(a.getLegajoId()).categoriaId(a.getCategoriaId())
                .dependenciaId(a.getDependenciaId()).horasCargo(a.getHorasCargo()).build()).toList();
    }

    @Override
    public List<Integer> categoriasEtecAsignadas() {
        return getEtecAsignacionCargoUseCase.getCategoriasAsignadas();
    }

    @Override
    public List<EscalaHoraGeneracion> escalasHoraEtec(Integer anho, Integer mes) {
        return getEscalaHoraEtecUseCase.findByPeriodo(anho, mes).stream()
                .map(e -> EscalaHoraGeneracion.builder().escalaHoraEtecId(e.getEscalaHoraEtecId())
                        .controlEtecId(e.getControlEtecId()).categoriaId(e.getCategoriaId())
                        .horasDesde(e.getHorasDesde()).horasHasta(e.getHorasHasta())
                        .montoFijo(e.getMontoFijo()).valorHora(e.getValorHora()).build()).toList();
    }

    private CargoLiquidacion.DependenciaDatos dependenciaDatos(Object obj) {
        if (obj == null) return null;
        var d = (um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia) obj;
        var f = d.getFacultad(); var g = d.getGeografica();
        return CargoLiquidacion.DependenciaDatos.builder()
                .dependenciaId(d.getDependenciaId()).nombre(d.getNombre()).acronimo(d.getAcronimo())
                .facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                .facultad(f == null ? null : CargoLiquidacion.FacultadDatos.builder()
                        .facultadId(f.getFacultadId()).nombre(f.getNombre()).reducido(f.getReducido())
                        .server(f.getServer()).backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                        .dbName(f.getDbName()).dsn(f.getDsn()).build())
                .geografica(g == null ? null : CargoLiquidacion.GeograficaDatos.builder()
                        .geograficaId(g.getGeograficaId()).nombre(g.getNombre()).reducido(g.getReducido())
                        .desarraigo(g.getDesarraigo()).geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build())
                .build();
    }

    private CategoriaLiquidacion categoria(Object obj) {
        if (obj == null) return null;
        var c = (um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria) obj;
        return CategoriaLiquidacion.builder().categoriaId(c.getCategoriaId()).nombre(c.getNombre())
                .basico(c.getBasico()).docente(c.getDocente()).noDocente(c.getNoDocente())
                .liquidaPorHora(c.getLiquidaPorHora()).estadoDocente(c.getEstadoDocente())
                .puntos(c.getPuntos()).etecHoras(c.getEtecHoras()).build();
    }

    private CategoriaLiquidacion categoriaCargo(Object obj) {
        if (obj == null) return null;
        var c = (um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.CategoriaResumen) obj;
        return CategoriaLiquidacion.builder().categoriaId(c.getCategoriaId()).nombre(c.getNombre())
                .basico(c.getBasico()).docente(c.getDocente()).noDocente(c.getNoDocente())
                .liquidaPorHora(c.getLiquidaPorHora()).estadoDocente(c.getEstadoDocente())
                .puntos(c.getPuntos()).etecHoras(c.getEtecHoras()).build();
    }

    private CategoriaLiquidacion categoriaFusion(Object obj) {
        if (obj == null) return null;
        var c = (um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CategoriaResumen) obj;
        return CategoriaLiquidacion.builder().categoriaId(c.getCategoriaId()).nombre(c.getNombre())
                .basico(c.getBasico()).docente(c.getDocente()).noDocente(c.getNoDocente())
                .liquidaPorHora(c.getLiquidaPorHora()).estadoDocente(c.getEstadoDocente())
                .puntos(c.getPuntos()).etecHoras(c.getEtecHoras()).build();
    }

    private CategoriaLiquidacion categoriaCursoCargo(Object obj) {
        if (obj == null) return null;
        var c = (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CategoriaResumen) obj;
        return CategoriaLiquidacion.builder().categoriaId(c.getCategoriaId()).nombre(c.getNombre())
                .basico(c.getBasico()).docente(c.getDocente()).noDocente(c.getNoDocente())
                .liquidaPorHora(c.getLiquidaPorHora()).estadoDocente(c.getEstadoDocente())
                .puntos(c.getPuntos()).etecHoras(c.getEtecHoras()).build();
    }

    private CargoGeneracion cargoGeneracion(Object obj) {
        var c = (um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.Cargo) obj;
        return CargoGeneracion.builder().legajoId(c.getLegajoId()).dependenciaId(c.getDependenciaId())
                .categoriaId(c.getCategoriaId()).jornada(c.getJornada()).presentismo(c.getPresentismo())
                .horasJornada(c.getHorasJornada()).categoria(categoriaCargo(c.getCategoria())).build();
    }

    private CursoFusionGeneracion cursoFusion(Object obj) {
        var cf = (um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion) obj;
        return CursoFusionGeneracion.builder().facultadId(cf.getFacultadId()).geograficaId(cf.getGeograficaId())
                .categoria(categoriaFusion(cf.getCategoria())).build();
    }

    private CursoCargoGeneracion cursoCargo(Object obj) {
        var cc = (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo) obj;
        var curso = cc.getCurso();
        return CursoCargoGeneracion.builder().legajoId(cc.getLegajoId()).categoriaId(cc.getCategoriaId())
                .cursoId(curso == null ? null : curso.getCursoId())
                .facultadId(curso == null ? null : curso.getFacultadId())
                .geograficaId(curso == null ? null : curso.getGeograficaId())
                .horasSemanales(cc.getHorasSemanales()).categoria(categoriaCursoCargo(cc.getCategoria())).build();
    }

    private NovedadGeneracion novedad(Object obj) {
        var n = (um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad) obj;
        CargoLiquidacion.DependenciaDatos dependencia = null;
        var d = n.getDependencia();
        if (d != null) {
            var f = d.getFacultad();
            var g = d.getGeografica();
            dependencia = CargoLiquidacion.DependenciaDatos.builder()
                    .dependenciaId(d.getDependenciaId()).nombre(d.getNombre()).acronimo(d.getAcronimo())
                    .facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                    .facultad(f == null ? null : CargoLiquidacion.FacultadDatos.builder()
                            .facultadId(f.getFacultadId()).nombre(f.getNombre()).reducido(f.getReducido()).build())
                    .geografica(g == null ? null : CargoLiquidacion.GeograficaDatos.builder()
                            .geograficaId(g.getGeograficaId()).nombre(g.getNombre()).reducido(g.getReducido()).build())
                    .build();
        }
        return NovedadGeneracion.builder().dependenciaId(n.getDependenciaId()).importe(n.getImporte())
                .dependencia(dependencia).build();
    }
}
