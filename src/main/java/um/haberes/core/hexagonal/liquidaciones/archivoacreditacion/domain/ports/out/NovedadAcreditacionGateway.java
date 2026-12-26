package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.NovedadAcreditacionView;

public interface NovedadAcreditacionGateway {

    List<NovedadAcreditacionView> porCodigo(Integer codigoId, Integer anho, Integer mes);
}
