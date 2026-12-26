package um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.ActividadPeriodo;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.out.ActividadPeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.entity.ActividadPeriodoEntity;
import um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.repository.JpaActividadPeriodoRepository;

@Component
@RequiredArgsConstructor
public class JpaActividadPeriodoRepositoryAdapter implements ActividadPeriodoRepository {
    private final JpaActividadPeriodoRepository repository;
    @Override public List<ActividadPeriodo> findAllByLegajoIdAndPeriodoGreaterThanEqual(Long legajoId, Long periodo) {
        return repository.findAllByLegajoIdAndPeriodoGreaterThanEqual(legajoId, periodo, Sort.by("anho", "mes").ascending())
                .stream().map(this::toDomain).toList();
    }
    private ActividadPeriodo toDomain(ActividadPeriodoEntity e) {
        return ActividadPeriodo.builder().actividadId(e.getActividadId()).legajoId(e.getLegajoId()).anho(e.getAnho()).mes(e.getMes())
                .docente(e.getDocente()).otras(e.getOtras()).clases(e.getClases()).dependenciaId(e.getDependenciaId())
                .periodo(e.getPeriodo()).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
