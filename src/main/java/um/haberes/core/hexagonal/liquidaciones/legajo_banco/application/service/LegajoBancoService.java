package um.haberes.core.hexagonal.liquidaciones.legajo_banco.application.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.application.exception.LegajoBancoException;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.in.LegajoBancoUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.out.LegajoBancoConsultaGateway;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.out.LegajoBancoRepository;

@Service
@RequiredArgsConstructor
public class LegajoBancoService implements LegajoBancoUseCase {
    private final LegajoBancoRepository repository;
    private final LegajoBancoConsultaGateway consultaGateway;

    @Override
    public List<LegajoBanco> findAllSantander(String salida, Integer anho, Integer mes, Integer dependenciaId) {
        List<Long> legajoIds = consultaGateway.legajoIdsConLiquidacionPorItemsNetoPositivo(anho, mes);
        List<LegajoBanco> legajoBancos = repository.findAllByLegajoIdInAndAnhoAndMesAndCbuLike(legajoIds, anho, mes, "072%");
        return filtrarSalida(legajoBancos, salida, dependenciaId);
    }

    @Override
    public List<LegajoBanco> findAllSantanderConCodigo(String salida, Integer anho, Integer mes, Integer dependenciaId, Integer codigoId) {
        List<Long> legajoIds = consultaGateway.legajoIdsConNovedadPorCodigo(codigoId, anho, mes);
        List<LegajoBanco> legajoBancos = repository.findAllByLegajoIdInAndAnhoAndMesAndCbuLike(legajoIds, anho, mes, "072%");
        return filtrarSalida(legajoBancos, salida, dependenciaId);
    }

    @Override
    public List<LegajoBanco> findAllOtrosBancos(String salida, Integer anho, Integer mes, Integer dependenciaId) {
        List<Long> legajoIds = consultaGateway.legajoIdsConLiquidacionPorItemsNetoPositivo(anho, mes);
        List<LegajoBanco> legajoBancos = repository.findAllByLegajoIdInAndAnhoAndMesAndCbuNotLike(legajoIds, anho, mes, "072%");
        return filtrarSalida(legajoBancos, salida, dependenciaId);
    }

    @Override
    public List<LegajoBanco> findAllOtrosBancosConCodigo(String salida, Integer anho, Integer mes, Integer dependenciaId, Integer codigoId) {
        List<Long> legajoIds = consultaGateway.legajoIdsConNovedadPorCodigo(codigoId, anho, mes);
        List<LegajoBanco> legajoBancos = repository.findAllByLegajoIdInAndAnhoAndMesAndCbuNotLike(legajoIds, anho, mes, "072%");
        return filtrarSalida(legajoBancos, salida, dependenciaId);
    }

    private List<LegajoBanco> filtrarSalida(List<LegajoBanco> legajoBancos, String salida, Integer dependenciaId) {
        if (salida.equals("T")) {
            if (dependenciaId == 0) return legajoBancos;
            return legajoBancos.stream().filter(lb -> Objects.equals(Objects.requireNonNull(lb.getLiquidacion()).getDependenciaId(), dependenciaId)).toList();
        }
        legajoBancos = legajoBancos.stream()
                .filter(lb -> Objects.equals(Objects.requireNonNull(lb.getLiquidacion()).getSalida(), salida)).toList();
        if (dependenciaId == 0) return legajoBancos;
        return legajoBancos.stream().filter(lb -> Objects.equals(Objects.requireNonNull(lb.getLiquidacion()).getDependenciaId(), dependenciaId)).toList();
    }

    @Override public List<LegajoBanco> findAllByLegajoId(Long legajoId) { return repository.findAllByLegajoIdOrderByAnhoDescMesDescCbuAsc(legajoId); }
    @Override public List<LegajoBanco> findAllPeriodoSantander(Long legajoId, Integer anho, Integer mes) { return repository.findAllByLegajoIdAndAnhoAndMesAndCbuLike(legajoId, anho, mes, "072%"); }
    @Override public List<LegajoBanco> findAllPeriodoOtrosBancos(Long legajoId, Integer anho, Integer mes) { return repository.findAllByLegajoIdAndAnhoAndMesAndCbuNotLike(legajoId, anho, mes, "072%"); }
    @Override public List<LegajoBanco> findAllPeriodo(Integer anho, Integer mes) { return repository.findAllByAnhoAndMes(anho, mes); }
    @Override public List<LegajoBanco> findAllByLegajoPeriodo(Long legajoId, Integer anho, Integer mes) { return repository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes); }
    @Override public List<LegajoBanco> findAllByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes) {
        if (legajoIds == null || legajoIds.isEmpty()) return List.of();
        return repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes);
    }
    @Override public List<LegajoBanco> findHistorialBasicoByLegajoIds(List<Long> legajoIds) {
        if (legajoIds == null || legajoIds.isEmpty()) return List.of();
        return repository.findHistorialBasicoByLegajoIds(legajoIds);
    }
    @Override public List<LegajoBanco> findAllByLegajoIdsAndPeriodoAndResto(List<Long> legajoIds, Integer anho, Integer mes, Byte resto) {
        if (legajoIds == null || legajoIds.isEmpty()) return List.of();
        return repository.findAllByLegajoIdInAndAnhoAndMesAndResto(legajoIds, anho, mes, resto);
    }
    @Override public LegajoBanco findLegajoCbuPrincipal(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMesAndResto(legajoId, anho, mes, (byte) 1)
                .orElseThrow(() -> new LegajoBancoException(legajoId, anho, mes));
    }
    @Override public LegajoBanco findByLegajoBancoId(Long legajoBancoId) {
        return repository.findByLegajoBancoId(legajoBancoId).orElseThrow(() -> new LegajoBancoException(legajoBancoId));
    }
    @Override public LegajoBanco findByUnique(Long legajoId, Integer anho, Integer mes, String cbu) {
        return repository.findByLegajoIdAndAnhoAndMesAndCbu(legajoId, anho, mes, cbu)
                .orElseThrow(() -> new LegajoBancoException(legajoId, anho, mes, cbu));
    }
    @Override public LegajoBanco findLastByLegajoId(Long legajoId) {
        return repository.findTopByLegajoIdOrderByAnhoDescMesDesc(legajoId).orElseThrow(() -> new LegajoBancoException(legajoId));
    }
    @Override @Transactional public void deleteAllByPeriodo(Integer anho, Integer mes) { repository.deleteAllByAnhoAndMes(anho, mes); }
    @Override public LegajoBanco add(LegajoBanco legajoBanco) {
        if (legajoBanco.getAcreditado() == null) legajoBanco.setAcreditado(BigDecimal.ZERO);
        return repository.save(legajoBanco);
    }
    @Override public LegajoBanco update(LegajoBanco newLegajoBanco, Long legajoBancoId) {
        return repository.findByLegajoBancoId(legajoBancoId).map(existing -> {
            LegajoBanco actualizado = LegajoBanco.builder().legajoBancoId(legajoBancoId)
                    .legajoId(newLegajoBanco.getLegajoId()).anho(newLegajoBanco.getAnho()).mes(newLegajoBanco.getMes())
                    .cbu(newLegajoBanco.getCbu()).fijo(newLegajoBanco.getFijo()).porcentaje(newLegajoBanco.getPorcentaje())
                    .resto(newLegajoBanco.getResto())
                    .acreditado(newLegajoBanco.getAcreditado() == null ? existing.getAcreditado() : newLegajoBanco.getAcreditado())
                    .build();
            return repository.save(actualizado);
        }).orElseThrow(() -> new LegajoBancoException(legajoBancoId));
    }
    @Override @Transactional public void deleteByLegajobancoId(Long legajoBancoId) { repository.deleteByLegajoBancoId(legajoBancoId); }
}
