package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;

public interface CategoriaGeneracionGateway {
    List<CategoriaLiquidacion> porPeriodo(Integer anho, Integer mes);
    List<CategoriaLiquidacion> docentes();
    List<CategoriaLiquidacion> noDocentes();
}
