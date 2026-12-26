package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.TotalNovedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.TotalNovedadRepository;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity.TotalNovedadEntity;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.repository.JpaTotalNovedadRepository;

@Component
@RequiredArgsConstructor
public class JpaTotalNovedadRepositoryAdapter implements TotalNovedadRepository {
    private final JpaTotalNovedadRepository repository;
    @Override public List<TotalNovedad> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream().map(this::toDomain).toList();
    }
    @Override public Optional<TotalNovedad> findByAnhoAndMesAndCodigoId(Integer anho, Integer mes, Integer codigoId) {
        return repository.findByAnhoAndMesAndCodigoId(anho, mes, codigoId).map(this::toDomain);
    }

    private TotalNovedad toDomain(TotalNovedadEntity e) {
        if (e == null) return null;
        return TotalNovedad.builder()
                .uniqueId(e.getUniqueId())
                .anho(e.getAnho())
                .mes(e.getMes())
                .codigoId(e.getCodigoId())
                .total(e.getTotal())
                .build();
    }
}
