package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.application.exception.CuentaException;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Cuenta;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out.CuentaExternoGateway;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.CuentaClient;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.dto.CuentaDto;

@Component
@RequiredArgsConstructor
public class CuentaExternoGatewayAdapter implements CuentaExternoGateway {
    private final CuentaClient client;

    @Override
    public List<Cuenta> findAll() {
        return client.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Cuenta> findByStrings(List<String> conditions, Boolean visible) {
        return client.findByStrings(conditions, visible).stream().map(this::toDomain).toList();
    }

    @Override
    public Cuenta findByNumeroCuenta(BigDecimal numeroCuenta) {
        var dto = client.findByNumeroCuenta(numeroCuenta);
        if (dto == null) throw new CuentaException(numeroCuenta);
        return toDomain(dto);
    }

    @Override
    public Cuenta findByCuentaContableId(Long cuentaContableId) {
        var dto = client.findByCuentaContableId(cuentaContableId);
        if (dto == null) throw new CuentaException(cuentaContableId);
        return toDomain(dto);
    }

    private Cuenta toDomain(CuentaDto d) {
        if (d == null) return null;
        return Cuenta.builder().numeroCuenta(d.getNumeroCuenta()).nombre(d.getNombre()).integradora(d.getIntegradora())
                .grado(d.getGrado()).grado1(d.getGrado1()).grado2(d.getGrado2()).grado3(d.getGrado3())
                .grado4(d.getGrado4()).geograficaId(d.getGeograficaId()).fechaBloqueo(d.getFechaBloqueo())
                .visible(d.getVisible()).cuentaContableId(d.getCuentaContableId()).build();
    }
}
