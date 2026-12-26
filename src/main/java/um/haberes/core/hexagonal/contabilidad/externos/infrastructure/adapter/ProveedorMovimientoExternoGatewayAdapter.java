package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.Comprobante;
import um.haberes.core.hexagonal.contabilidad.externos.domain.model.ProveedorMovimiento;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.out.ProveedorMovimientoExternoGateway;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.ProveedorMovimientoClient;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.dto.ComprobanteDto;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.client.dto.ProveedorMovimientoDto;

@Component
@RequiredArgsConstructor
public class ProveedorMovimientoExternoGatewayAdapter implements ProveedorMovimientoExternoGateway {
    private final ProveedorMovimientoClient client;

    @Override
    public ProveedorMovimiento findByOrdenPago(Integer prefijo, Long numeroComprobante) {
        return toDomain(client.findByOrdenPago(prefijo, numeroComprobante));
    }

    @Override
    public ProveedorMovimiento findLastOrdenPago(Integer prefijo) {
        return toDomain(client.findLastOrdenPago(prefijo));
    }

    @Override
    public ProveedorMovimiento add(ProveedorMovimiento movimiento) {
        return toDomain(client.add(toDto(movimiento)));
    }

    private ProveedorMovimiento toDomain(ProveedorMovimientoDto d) {
        if (d == null) return null;
        return ProveedorMovimiento.builder().proveedorMovimientoId(d.getProveedorMovimientoId())
                .proveedorId(d.getProveedorId()).nombreBeneficiario(d.getNombreBeneficiario())
                .comprobanteId(d.getComprobanteId()).fechaComprobante(d.getFechaComprobante())
                .fechaVencimiento(d.getFechaVencimiento()).prefijo(d.getPrefijo())
                .numeroComprobante(d.getNumeroComprobante()).netoSinDescuento(d.getNetoSinDescuento())
                .descuento(d.getDescuento()).neto(d.getNeto()).importe(d.getImporte()).cancelado(d.getCancelado())
                .fechaContable(d.getFechaContable()).ordenContable(d.getOrdenContable()).concepto(d.getConcepto())
                .fechaAnulacion(d.getFechaAnulacion()).conCargo(d.getConCargo())
                .solicitaFactura(d.getSolicitaFactura()).geograficaId(d.getGeograficaId())
                .comprobante(toComprobante(d.getComprobanteDto())).build();
    }

    private Comprobante toComprobante(ComprobanteDto c) {
        if (c == null) return null;
        return Comprobante.builder().comprobanteId(c.getComprobanteId()).descripcion(c.getDescripcion())
                .tipoTransaccionId(c.getTipoTransaccionId()).ordenPago(c.getOrdenPago())
                .aplicaPendiente(c.getAplicaPendiente()).cuentaCorriente(c.getCuentaCorriente())
                .debita(c.getDebita()).diasVigencia(c.getDiasVigencia())
                .facturacionElectronica(c.getFacturacionElectronica())
                .comprobanteAfipId(c.getComprobanteAfipId()).puntoVenta(c.getPuntoVenta())
                .letraComprobante(c.getLetraComprobante()).build();
    }

    private ProveedorMovimientoDto toDto(ProveedorMovimiento m) {
        if (m == null) return null;
        return new ProveedorMovimientoDto(m.getProveedorMovimientoId(), m.getProveedorId(), m.getNombreBeneficiario(),
                m.getComprobanteId(), m.getFechaComprobante(), m.getFechaVencimiento(), m.getPrefijo(),
                m.getNumeroComprobante(), m.getNetoSinDescuento(), m.getDescuento(), m.getNeto(), m.getImporte(),
                m.getCancelado(), m.getFechaContable(), m.getOrdenContable(), m.getConcepto(), m.getFechaAnulacion(),
                m.getConCargo(), m.getSolicitaFactura(), m.getGeograficaId(), toComprobanteDto(m.getComprobante()));
    }

    private ComprobanteDto toComprobanteDto(Comprobante c) {
        if (c == null) return null;
        return new ComprobanteDto(c.getComprobanteId(), c.getDescripcion(), c.getTipoTransaccionId(),
                c.getOrdenPago(), c.getAplicaPendiente(), c.getCuentaCorriente(), c.getDebita(), c.getDiasVigencia(),
                c.getFacturacionElectronica(), c.getComprobanteAfipId(), c.getPuntoVenta(), c.getLetraComprobante());
    }
}
