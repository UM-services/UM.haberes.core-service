package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out;

import java.time.OffsetDateTime;
import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.AcreditacionPagoView;

public interface AcreditacionPagoArchivoGateway {

    Optional<AcreditacionPagoView> porUnique(Integer anho, Integer mes, OffsetDateTime fechaPago);
}
