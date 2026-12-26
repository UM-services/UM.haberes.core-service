package um.haberes.core.hexagonal.liquidaciones.adicional.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.adicional.application.exception.LiquidacionAdicionalException;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.GetLiquidacionAdicionalUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.ManageLiquidacionAdicionalUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.out.LiquidacionAdicionalRepository;

@Service
@RequiredArgsConstructor
public class LiquidacionAdicionalService implements GetLiquidacionAdicionalUseCase, ManageLiquidacionAdicionalUseCase {
    private final LiquidacionAdicionalRepository repository;

    @Override public List<LiquidacionAdicional> findAllByLegajo(Long legajoId, Integer anho, Integer mes) {
        return repository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }
    @Override public List<LiquidacionAdicional> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }
    @Override public LiquidacionAdicional findByDependencia(Long legajoId, Integer anho, Integer mes, Integer dependenciaId) {
        return repository.findByLegajoIdAndAnhoAndMesAndDependenciaId(legajoId, anho, mes, dependenciaId)
                .orElseThrow(() -> new LiquidacionAdicionalException(legajoId, anho, mes, dependenciaId));
    }
    @Override public List<LiquidacionAdicional> findAllByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes) {
        if (legajoIds == null || legajoIds.isEmpty()) return List.of();
        return repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes);
    }
    @Override @Transactional public void deleteAllByLegajo(Long legajoId, Integer anho, Integer mes) {
        repository.deleteAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }
    @Override public LiquidacionAdicional add(LiquidacionAdicional liquidacionAdicional) {
        return repository.save(liquidacionAdicional);
    }
}
