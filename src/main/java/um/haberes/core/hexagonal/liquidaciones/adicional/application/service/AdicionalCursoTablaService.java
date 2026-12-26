package um.haberes.core.hexagonal.liquidaciones.adicional.application.service;

import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.adicional.application.exception.AdicionalCursoTablaException;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoTabla;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.GetAdicionalCursoTablaUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.out.AdicionalCursoTablaRepository;
import um.haberes.core.util.Periodo;

@Service
@RequiredArgsConstructor
public class AdicionalCursoTablaService implements GetAdicionalCursoTablaUseCase {
    private final AdicionalCursoTablaRepository repository;
    @Override public List<AdicionalCursoTabla> findAll() { return repository.findAll(); }
    @Override public AdicionalCursoTabla findByAdicionalCursoTablaId(Long adicionalCursoTablaId) {
        return repository.findByAdicionalCursoTablaId(adicionalCursoTablaId)
                .orElseThrow(() -> new AdicionalCursoTablaException(adicionalCursoTablaId));
    }
    @Override public AdicionalCursoTabla findByFacultadIdAndPeriodo(Integer facultadId, Integer anho, Integer mes) {
        return repository.findByFacultadIdAndGeograficaIdIsNullAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(
                facultadId, Periodo.toLong(anho, mes), Periodo.toLong(anho, mes))
                .orElseThrow(() -> new AdicionalCursoTablaException(facultadId, anho, mes));
    }
    @Override public AdicionalCursoTabla findByFacultadIdAndGeograficaIdAndPeriodo(Integer facultadId, Integer geograficaId, Integer anho, Integer mes) {
        return repository.findByFacultadIdAndGeograficaIdAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(
                facultadId, geograficaId, Periodo.toLong(anho, mes), Periodo.toLong(anho, mes))
                .orElseThrow(() -> new AdicionalCursoTablaException(facultadId, geograficaId, anho, mes));
    }
    @Override public List<AdicionalCursoTabla> findAllByFacultadesAndPeriodo(Set<Integer> facultadIds, Integer anho, Integer mes) {
        return repository.findAllByFacultadIdInAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(
                facultadIds, Periodo.toLong(anho, mes), Periodo.toLong(anho, mes));
    }
}
