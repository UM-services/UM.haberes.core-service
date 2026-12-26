package um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in;

import java.util.List;
import java.util.Set;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoTabla;

public interface GetAdicionalCursoTablaUseCase {
    List<AdicionalCursoTabla> findAll();
    AdicionalCursoTabla findByAdicionalCursoTablaId(Long adicionalCursoTablaId);
    AdicionalCursoTabla findByFacultadIdAndPeriodo(Integer facultadId, Integer anho, Integer mes);
    AdicionalCursoTabla findByFacultadIdAndGeograficaIdAndPeriodo(Integer facultadId, Integer geograficaId, Integer anho, Integer mes);
    List<AdicionalCursoTabla> findAllByFacultadesAndPeriodo(Set<Integer> facultadIds, Integer anho, Integer mes);
}
