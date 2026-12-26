package um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco;

public interface LegajoBancoUseCase {
    List<LegajoBanco> findAllSantander(String salida, Integer anho, Integer mes, Integer dependenciaId);
    List<LegajoBanco> findAllSantanderConCodigo(String salida, Integer anho, Integer mes, Integer dependenciaId, Integer codigoId);
    List<LegajoBanco> findAllOtrosBancos(String salida, Integer anho, Integer mes, Integer dependenciaId);
    List<LegajoBanco> findAllOtrosBancosConCodigo(String salida, Integer anho, Integer mes, Integer dependenciaId, Integer codigoId);
    List<LegajoBanco> findAllByLegajoId(Long legajoId);
    List<LegajoBanco> findAllPeriodoSantander(Long legajoId, Integer anho, Integer mes);
    List<LegajoBanco> findAllPeriodoOtrosBancos(Long legajoId, Integer anho, Integer mes);
    List<LegajoBanco> findAllPeriodo(Integer anho, Integer mes);
    List<LegajoBanco> findAllByLegajoPeriodo(Long legajoId, Integer anho, Integer mes);
    List<LegajoBanco> findAllByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes);
    List<LegajoBanco> findHistorialBasicoByLegajoIds(List<Long> legajoIds);
    List<LegajoBanco> findAllByLegajoIdsAndPeriodoAndResto(List<Long> legajoIds, Integer anho, Integer mes, Byte resto);
    LegajoBanco findLegajoCbuPrincipal(Long legajoId, Integer anho, Integer mes);
    LegajoBanco findByLegajoBancoId(Long legajoBancoId);
    LegajoBanco findByUnique(Long legajoId, Integer anho, Integer mes, String cbu);
    LegajoBanco findLastByLegajoId(Long legajoId);
    void deleteAllByPeriodo(Integer anho, Integer mes);
    LegajoBanco add(LegajoBanco legajoBanco);
    LegajoBanco update(LegajoBanco legajoBanco, Long legajoBancoId);
    void deleteByLegajobancoId(Long legajoBancoId);
}
