package um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.model.LegajoInasistencia;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.ports.out.LegajoInasistenciaRepository;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.entity.LegajoInasistenciaEntity;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.repository.JpaLegajoInasistenciaRepository;

@Component
@RequiredArgsConstructor
public class JpaLegajoInasistenciaRepositoryAdapter implements LegajoInasistenciaRepository {
    private final JpaLegajoInasistenciaRepository repository;

    @Override
    public Optional<LegajoInasistencia> findByLegajoIdAndAnhoAndMesAndFacultadIdAndGeograficaId(
            Long legajoId, Integer anho, Integer mes, Integer facultadId, Integer geograficaId) {
        return repository.findByLegajoIdAndAnhoAndMesAndFacultadIdAndGeograficaId(
                legajoId, anho, mes, facultadId, geograficaId).map(this::toDomain);
    }
    private LegajoInasistencia toDomain(LegajoInasistenciaEntity e) {
        if (e == null) return null;
        return LegajoInasistencia.builder()
                .legajoInasistenciaId(e.getLegajoInasistenciaId()).legajoId(e.getLegajoId())
                .anho(e.getAnho()).mes(e.getMes()).facultadId(e.getFacultadId())
                .geograficaId(e.getGeograficaId()).cantidadInasistencias(e.getCantidadInasistencias())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
