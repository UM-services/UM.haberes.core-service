package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out;

import java.time.OffsetDateTime;
import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LiquidacionAcreditacion;

public interface LiquidacionArchivoGateway {

    List<LiquidacionAcreditacion> porPeriodo(Integer anho, Integer mes);

    void acreditar(LiquidacionAcreditacion liquidacion, OffsetDateTime fechaAcreditacion);
}
