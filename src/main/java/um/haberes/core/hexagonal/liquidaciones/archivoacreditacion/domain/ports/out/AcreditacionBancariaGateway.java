package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ExcluidoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoBancoView;

/** Acceso legacy de acreditación bancaria (legajo_banco, excluido y orden de pago). */
public interface AcreditacionBancariaGateway {

    List<LegajoBancoView> legajosSantander(String salida, Integer anho, Integer mes, Integer dependenciaId);

    List<LegajoBancoView> legajosSantanderConCodigo(String salida, Integer anho, Integer mes,
            Integer dependenciaId, Integer codigoId);

    List<LegajoBancoView> legajosOtrosBancos(String salida, Integer anho, Integer mes, Integer dependenciaId);

    List<LegajoBancoView> legajosOtrosBancosConCodigo(String salida, Integer anho, Integer mes,
            Integer dependenciaId, Integer codigoId);

    LegajoBancoView buscarLegajoPorUnique(Long legajoId, Integer anho, Integer mes, String cbu);

    LegajoBancoView buscarUltimoLegajo(Long legajoId);

    List<LegajoBancoView> legajosPorPeriodo(Long legajoId, Integer anho, Integer mes);

    List<LegajoBancoView> legajosPorLegajoIdsYPeriodo(List<Long> legajoIds, Integer anho, Integer mes);

    /** Historial básico (sin persona ni liquidación) ordenado por legajo y período descendente. */
    List<LegajoBancoView> historialBasicoPorLegajos(List<Long> legajoIds);

    void agregarLegajo(LegajoBancoView fila);

    void actualizarLegajo(LegajoBancoView fila);

    List<ExcluidoView> excluidosPorPeriodo(Integer anho, Integer mes);

    void eliminarExcluido(Long legajoId, Integer anho, Integer mes);

    void generarOrdenPago(Integer anho, Integer mes, OffsetDateTime fechaPago, BigDecimal totalSantander,
            BigDecimal totalOtrosBancos, boolean individual, Integer prefijo);
}
