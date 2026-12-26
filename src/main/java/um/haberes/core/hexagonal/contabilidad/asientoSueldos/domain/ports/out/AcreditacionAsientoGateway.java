package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AcreditacionAsiento;

public interface AcreditacionAsientoGateway {

    Optional<AcreditacionAsiento> porPeriodo(Integer anho, Integer mes);

    void actualizar(AcreditacionAsiento acreditacion);
}
