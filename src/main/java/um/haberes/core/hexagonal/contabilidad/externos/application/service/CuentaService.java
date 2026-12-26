package um.haberes.core.hexagonal.contabilidad.externos.application.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Cuenta;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetCuentaExternaUseCase;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out.CuentaExternoGateway;

@Service
@RequiredArgsConstructor
public class CuentaService implements GetCuentaExternaUseCase {
    private final CuentaExternoGateway gateway;

    @Override
    public List<Cuenta> findAll() {
        return gateway.findAll();
    }

    @Override
    public List<Cuenta> findByStrings(List<String> conditions, Boolean visible) {
        return gateway.findByStrings(conditions, visible);
    }

    @Override
    public Cuenta findByNumeroCuenta(BigDecimal numeroCuenta) {
        return gateway.findByNumeroCuenta(numeroCuenta);
    }

    @Override
    public Cuenta findByCuentaContableId(Long cuentaContableId) {
        return gateway.findByCuentaContableId(cuentaContableId);
    }
}
