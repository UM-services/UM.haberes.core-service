package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.PreparacionAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ProgresoArchivoAcreditacionJob;

public interface PrepararAcreditacionesUseCase {

    PreparacionAcreditacion prepararPeriodo(Integer anho, Integer mes);

    PreparacionAcreditacion prepararPeriodo(Integer anho, Integer mes, ProgresoArchivoAcreditacionJob progreso);

    PreparacionAcreditacion prepararPorCodigo(Integer anho, Integer mes, Integer codigoId);

    PreparacionAcreditacion prepararPorCodigo(Integer anho, Integer mes, Integer codigoId,
            ProgresoArchivoAcreditacionJob progreso);

    PreparacionAcreditacion prepararLegajo(Long legajoId, Integer anho, Integer mes);
}
