package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out;

import java.util.List;
import java.util.Map;

import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.ControlGeneracionCargos;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CursoCargoGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CursoFusionGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.EscalaHoraGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.EtecAsignacionGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.NovedadGeneracion;

public interface GeneracionCargosDatosPort {
    ControlGeneracionCargos control(Integer anho, Integer mes);
    Map<String, CargoLiquidacion.DependenciaDatos> dependenciasPorSede();
    List<CargoGeneracion> cargosDocentes(Long legajoId, Integer anho, Integer mes);
    List<CargoGeneracion> cargosNoDocentes(Long legajoId, Integer anho, Integer mes);
    List<CursoFusionGeneracion> cursosFusion(Long legajoId, Integer anho, Integer mes);
    List<CursoCargoGeneracion> cursosCargo(Long legajoId, Integer anho, Integer mes);
    List<CursoCargoGeneracion> cursosCargoPeriodo(Integer anho, Integer mes);
    List<NovedadGeneracion> novedades(Long legajoId, Integer anho, Integer mes, Integer codigoId);
    CategoriaLiquidacion categoria(Integer categoriaId, Integer anho, Integer mes);
    List<CategoriaLiquidacion> categoriasConPuntos(Integer anho, Integer mes);
    List<EtecAsignacionGeneracion> asignacionesEtec(Long legajoId, Integer anho, Integer mes);
    List<Integer> categoriasEtecAsignadas();
    List<EscalaHoraGeneracion> escalasHoraEtec(Integer anho, Integer mes);
}
