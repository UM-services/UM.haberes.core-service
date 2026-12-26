package um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.application.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.application.exception.ModoLiquidacionException;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.model.ModoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.ports.in.GetModoLiquidacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.ports.out.ModoLiquidacionRepository;

@Service
@RequiredArgsConstructor
public class ModoLiquidacionService implements GetModoLiquidacionUseCase {
    private final ModoLiquidacionRepository repository;

    @Override
    public List<ModoLiquidacion> findAll() {
        return repository.findAll();
    }

    @Override
    public ModoLiquidacion findByModoLiquidacionId(Integer modoLiquidacionId) {
        return repository.findByModoLiquidacionId(modoLiquidacionId)
                .orElseThrow(() -> new ModoLiquidacionException(modoLiquidacionId));
    }

    @Override
    public Optional<ModoLiquidacion> findOptionalById(Integer modoLiquidacionId) {
        return modoLiquidacionId == null ? Optional.empty() : repository.findByModoLiquidacionId(modoLiquidacionId);
    }
}
