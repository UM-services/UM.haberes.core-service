package um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out;

import java.math.BigDecimal;
import java.util.List;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Cuenta;

public interface CuentaExternoGateway {
    List<Cuenta> findAll();
    List<Cuenta> findByStrings(List<String> conditions, Boolean visible);
    Cuenta findByNumeroCuenta(BigDecimal numeroCuenta);
    Cuenta findByCuentaContableId(Long cuentaContableId);
}
