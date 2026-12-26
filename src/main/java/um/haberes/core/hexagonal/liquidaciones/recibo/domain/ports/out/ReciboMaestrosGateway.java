package um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.CodigoGrupoView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ControlPeriodoView;

/** Contrato cross-slice de datos maestros requeridos por el recibo. */
public interface ReciboMaestrosGateway {

    ControlPeriodoView controlPeriodo(Integer anho, Integer mes);

    List<CodigoGrupoView> gruposCodigo();
}
