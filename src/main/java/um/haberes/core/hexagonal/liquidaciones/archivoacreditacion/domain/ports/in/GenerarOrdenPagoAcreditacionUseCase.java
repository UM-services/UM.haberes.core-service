package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in;

import java.time.LocalDate;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.OrdenPagoAcreditacion;

public interface GenerarOrdenPagoAcreditacionUseCase {

    OrdenPagoAcreditacion estado(Integer anho, Integer mes, LocalDate fechaPago);

    OrdenPagoAcreditacion generar(Integer anho, Integer mes, LocalDate fechaPago, boolean forzarParcial);
}
