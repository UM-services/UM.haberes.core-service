package um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ArchivoAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.VarianteAfip;

public interface GenerarArchivoAfipUseCase {

    ArchivoAfip generar(Integer anho, Integer mes, VarianteAfip variante);
}
