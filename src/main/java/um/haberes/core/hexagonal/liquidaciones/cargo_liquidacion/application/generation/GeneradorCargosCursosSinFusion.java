package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.generation;

import java.util.List;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.exception.CargoLiquidacionException;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.ContextoGeneracionCargos;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.UniversoCargos;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.GeneracionCargosDatosPort;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.GeneradorCargosLiquidacion;

@Component
@Order(30)
@RequiredArgsConstructor
public class GeneradorCargosCursosSinFusion implements GeneradorCargosLiquidacion {
    private final GeneracionCargosDatosPort datos;
    @Override public UniversoCargos universo() { return UniversoCargos.DOCENTE; }
    @Override public boolean aplica(ContextoGeneracionCargos contexto) { return contexto.porLegajo() && contexto.sinFusion(); }
    @Override public List<CargoLiquidacion> cargos(ContextoGeneracionCargos contexto) {
        return datos.cursosCargo(contexto.legajoId(), contexto.anho(), contexto.mes()).stream()
                .filter(cursoCargo -> cursoCargo.getCategoriaId() != null)
                .filter(cursoCargo -> !GeneradorCargosEtecHoras.FACULTAD_ETEC.equals(cursoCargo.getFacultadId()))
                .map(cursoCargo -> CargoLiquidacionFactory.deCurso(contexto,
                        dependencia(contexto, cursoCargo.getFacultadId(), cursoCargo.getGeograficaId()),
                        cursoCargo.getCategoria())).toList();
    }
    private CargoLiquidacion.DependenciaDatos dependencia(ContextoGeneracionCargos contexto, Integer facultadId,
                                                          Integer geograficaId) {
        var dependencia = contexto.dependenciasPorSede().get(facultadId + "." + geograficaId);
        if (dependencia == null) throw new CargoLiquidacionException("No existe la dependencia del curso " + facultadId + "." + geograficaId);
        return dependencia;
    }
}
