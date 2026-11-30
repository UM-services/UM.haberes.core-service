package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.InicioArchivoAcreditacionJob;

public interface CrearArchivoAcreditacionJobUseCase {

    InicioArchivoAcreditacionJob crear(BancoArchivoAcreditacion banco, ArchivoAcreditacionFiltro filtro,
            Long usuarioId, String usuarioLogin);
}
