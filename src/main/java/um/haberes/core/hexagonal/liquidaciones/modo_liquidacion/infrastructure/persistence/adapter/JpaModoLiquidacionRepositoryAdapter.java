package um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.model.ModoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.ports.out.ModoLiquidacionRepository;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.infrastructure.persistence.entity.ModoLiquidacionEntity;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.infrastructure.persistence.repository.JpaModoLiquidacionRepository;

@Component
@RequiredArgsConstructor
public class JpaModoLiquidacionRepositoryAdapter implements ModoLiquidacionRepository {
    private final JpaModoLiquidacionRepository repository;

    @Override
    public List<ModoLiquidacion> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<ModoLiquidacion> findByModoLiquidacionId(Integer modoLiquidacionId) {
        return repository.findByModoLiquidacionId(modoLiquidacionId).map(this::toDomain);
    }

    private ModoLiquidacion toDomain(ModoLiquidacionEntity e) {
        if (e == null) return null;
        return ModoLiquidacion.builder().modoLiquidacionId(e.getModoLiquidacionId()).descripcion(e.getDescripcion())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
