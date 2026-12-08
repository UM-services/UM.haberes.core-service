package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.persistence.adapter;

import java.util.List;

import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ItemDetalleRepository;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.persistence.entity.ItemDetalleEntity;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.persistence.mapper.ItemDetalleMapper;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.persistence.repository.JpaItemDetalleRepository;

@Repository
@RequiredArgsConstructor
public class JpaItemDetalleRepositoryAdapter implements ItemDetalleRepository {

    private final JpaItemDetalleRepository repository;
    private final ItemDetalleMapper mapper;

    @Override
    public List<ItemDetalle> findAllByLegajo(Long legajoId, Integer anho, Integer mes) {
        return repository.findAllByLegajoIdAndAnhoAndMesOrderByOrdenAscCodigoIdAsc(legajoId, anho, mes)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<ItemDetalle> replace(Long legajoId, Integer anho, Integer mes,
            List<ItemDetalle> filas) {
        repository.deleteAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
        repository.flush();
        List<ItemDetalleEntity> entities = filas.stream()
                .map(mapper::toEntity)
                .peek(entity -> {
                    entity.setItemDetalleId(null);
                    entity.setLegajoId(legajoId);
                    entity.setAnho(anho);
                    entity.setMes(mes);
                })
                .toList();
        return repository.saveAll(entities).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteByLegajo(Long legajoId, Integer anho, Integer mes) {
        repository.deleteAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
        repository.flush();
    }
}
