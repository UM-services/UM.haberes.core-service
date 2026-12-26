package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadAcumulado;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.NovedadAcumuladoRepository;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity.NovedadAcumuladoEntity;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.repository.JpaNovedadAcumuladoRepository;

@Component
@RequiredArgsConstructor
public class JpaNovedadAcumuladoRepositoryAdapter implements NovedadAcumuladoRepository {
    private final JpaNovedadAcumuladoRepository repository;
    @Override public List<NovedadAcumulado> findAllByCodigoIdAndAnhoAndMes(Integer codigoId, Integer anho, Integer mes) {
        return repository.findAllByCodigoIdAndAnhoAndMes(codigoId, anho, mes).stream().map(this::toDomain).toList();
    }

    private NovedadAcumulado toDomain(NovedadAcumuladoEntity e) {
        if (e == null) return null;
        return NovedadAcumulado.builder()
                .unified(e.getUnified())
                .legajoId(e.getLegajoId())
                .anho(e.getAnho())
                .mes(e.getMes())
                .codigoId(e.getCodigoId())
                .importe(e.getImporte())
                .cantidad(e.getCantidad())
                .build();
    }
}
