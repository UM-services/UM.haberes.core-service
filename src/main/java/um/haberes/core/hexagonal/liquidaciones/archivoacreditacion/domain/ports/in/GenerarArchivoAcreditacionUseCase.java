package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ProgresoArchivoAcreditacionJob;

public interface GenerarArchivoAcreditacionUseCase {

    ArchivoAcreditacion generarSantander(ArchivoAcreditacionFiltro filtro);

    ArchivoAcreditacion generarSantander(ArchivoAcreditacionFiltro filtro, ProgresoArchivoAcreditacionJob progreso);

    ArchivoAcreditacion generarOtrosBancos(ArchivoAcreditacionFiltro filtro);

    ArchivoAcreditacion generarOtrosBancos(ArchivoAcreditacionFiltro filtro, ProgresoArchivoAcreditacionJob progreso);
}
