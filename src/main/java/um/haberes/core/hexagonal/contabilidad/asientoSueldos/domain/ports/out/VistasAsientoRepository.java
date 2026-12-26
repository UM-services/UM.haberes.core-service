package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporte;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoSueldo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoTotal;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalMensual;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalida;

public interface VistasAsientoRepository {
    List<TotalMensual> findAllTotalMensualByPeriodo(Integer anho, Integer mes);
    Optional<TotalMensual> findTotalMensualByUnique(Integer anho, Integer mes, Integer codigoId);
    Optional<TotalSalida> findTotalSalidaByPeriodo(Integer anho, Integer mes);
    List<ImputadoSueldo> findAllImputadoSueldoByPeriodo(Integer anho, Integer mes);
    List<ImputadoAporte> findAllImputadoAporteByPeriodo(Integer anho, Integer mes);
    Optional<ImputadoTotal> findImputadoTotalByPeriodo(Integer anho, Integer mes);
}
