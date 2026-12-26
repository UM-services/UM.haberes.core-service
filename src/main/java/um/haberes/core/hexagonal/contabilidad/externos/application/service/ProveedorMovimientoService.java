package um.haberes.core.hexagonal.contabilidad.externos.application.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.ProveedorMovimiento;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetProveedorMovimientoExternoUseCase;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out.ProveedorMovimientoExternoGateway;

@Service
@RequiredArgsConstructor
public class ProveedorMovimientoService implements GetProveedorMovimientoExternoUseCase {
    private final ProveedorMovimientoExternoGateway gateway;

    @Override
    public ProveedorMovimiento findByOrdenPago(Integer prefijo, Long numeroComprobante) {
        return gateway.findByOrdenPago(prefijo, numeroComprobante);
    }

    @Override
    public ProveedorMovimiento findLastOrdenPago(Integer prefijo) {
        return gateway.findLastOrdenPago(prefijo);
    }

    @Override
    public ProveedorMovimiento add(ProveedorMovimiento proveedorMovimiento) {
        return gateway.add(proveedorMovimiento);
    }

    @Override
    public ProveedorMovimiento registrarOrdenPago(Integer ejercicioId, Integer anho, Integer mes,
                                                   OffsetDateTime fechaPago, Long numeroComprobante) {
        ProveedorMovimiento movimiento = ProveedorMovimiento.builder()
                .nombreBeneficiario("Personal Administrativo y Docente")
                .comprobanteId(6)
                .fechaComprobante(fechaPago)
                .fechaVencimiento(fechaPago)
                .prefijo(ejercicioId)
                .numeroComprobante(numeroComprobante)
                .netoSinDescuento(BigDecimal.ZERO)
                .descuento(BigDecimal.ZERO)
                .neto(BigDecimal.ZERO)
                .importe(BigDecimal.ZERO)
                .cancelado(BigDecimal.ZERO)
                .fechaContable(null)
                .ordenContable(0)
                .concepto("Sueldos mes " + String.format("%02d", mes) + "/" + anho)
                .fechaAnulacion(null)
                .conCargo((byte) 0)
                .solicitaFactura((byte) 0)
                .geograficaId(null)
                .comprobante(null)
                .build();
        return gateway.add(movimiento);
    }
}
