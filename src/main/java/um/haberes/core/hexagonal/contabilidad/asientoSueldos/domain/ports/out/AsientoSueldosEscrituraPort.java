package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out;

import java.time.OffsetDateTime;
import java.util.List;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoPersistido;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosLinea;

/** Escritura y lectura del asiento de sueldos en tesoreria-core. */
public interface AsientoSueldosEscrituraPort {

    AsientoPersistido registrar(OffsetDateTime fecha, Integer numero, String vinculo, String concepto,
            List<AsientoSueldosLinea> lineas);

    AsientoPersistido consultar(OffsetDateTime fecha, Integer orden);

    void eliminar(OffsetDateTime fecha, Integer orden);
}
