package um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.model.InasistenciaDescuento;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.ports.out.InasistenciaDescuentoRepository;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.entity.InasistenciaDescuentoEntity;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.repository.JpaInasistenciaDescuentoRepository;

@Component
@RequiredArgsConstructor
public class JpaInasistenciaDescuentoRepositoryAdapter implements InasistenciaDescuentoRepository {
    private final JpaInasistenciaDescuentoRepository repository;

    @Override
    public Optional<InasistenciaDescuento> findByFacultadIdAndGeograficaIdAndDesdeGreaterThanEqualAndHastaLessThanEqual(
            Integer facultadId, Integer geograficaId, Integer inasistenciasMin, Integer inasistenciasMay) {
        return repository.findByFacultadIdAndGeograficaIdAndDesdeGreaterThanEqualAndHastaLessThanEqual(
                facultadId, geograficaId, inasistenciasMin, inasistenciasMay).map(this::toDomain);
    }
    private InasistenciaDescuento toDomain(InasistenciaDescuentoEntity e) {
        if (e == null) return null;
        return InasistenciaDescuento.builder()
                .inasistenciaDescuentoId(e.getInasistenciaDescuentoId()).facultadId(e.getFacultadId())
                .geograficaId(e.getGeograficaId()).desde(e.getDesde()).hasta(e.getHasta())
                .porcentaje(e.getPorcentaje()).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
