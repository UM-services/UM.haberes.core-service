package um.haberes.core.hexagonal.contabilidad.externos.application.exception;

import java.math.BigDecimal;

public class CuentaException extends RuntimeException {
    public CuentaException(BigDecimal numeroCuenta) {
        super("Cannot find Cuenta " + numeroCuenta);
    }
    public CuentaException(Long cuentaContableId) {
        super("Cannot find Cuenta (id) " + cuentaContableId);
    }
}
