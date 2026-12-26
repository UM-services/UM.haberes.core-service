package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ControlAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ControlAcreditacionFiltro;

public interface ConsultarControlAcreditacionUseCase {

    ControlAcreditacion consultar(ControlAcreditacionFiltro filtro);
}
