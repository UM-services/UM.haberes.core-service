package um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.NovedadFiscalView;

public interface NovedadGateway {
    List<NovedadFiscalView> porCodigo(Integer codigoId, Integer anho, Integer mes);
}
