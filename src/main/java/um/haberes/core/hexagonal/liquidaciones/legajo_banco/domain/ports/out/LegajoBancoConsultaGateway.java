package um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.out;

import java.util.List;

public interface LegajoBancoConsultaGateway {
    List<Long> legajoIdsConLiquidacionPorItemsNetoPositivo(Integer anho, Integer mes);
    List<Long> legajoIdsConNovedadPorCodigo(Integer codigoId, Integer anho, Integer mes);
}
