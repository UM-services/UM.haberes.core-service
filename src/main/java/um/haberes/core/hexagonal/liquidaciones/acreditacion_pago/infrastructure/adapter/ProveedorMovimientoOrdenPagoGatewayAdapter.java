package um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.infrastructure.adapter;

import java.time.OffsetDateTime;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetProveedorMovimientoExternoUseCase;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.ProveedorMovimientoOrdenPago;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.out.ProveedorMovimientoOrdenPagoGateway;

@Component
@RequiredArgsConstructor
public class ProveedorMovimientoOrdenPagoGatewayAdapter implements ProveedorMovimientoOrdenPagoGateway {
    private final GetProveedorMovimientoExternoUseCase useCase;

    @Override
    public ProveedorMovimientoOrdenPago findByOrdenPago(Integer prefijo, Long numeroComprobante) {
        var m = useCase.findByOrdenPago(prefijo, numeroComprobante);
        if (m == null) return null;
        return ProveedorMovimientoOrdenPago.builder().proveedorMovimientoId(m.getProveedorMovimientoId())
                .proveedorId(m.getProveedorId()).nombreBeneficiario(m.getNombreBeneficiario())
                .comprobanteId(m.getComprobanteId()).fechaComprobante(m.getFechaComprobante())
                .fechaVencimiento(m.getFechaVencimiento()).prefijo(m.getPrefijo())
                .numeroComprobante(m.getNumeroComprobante()).netoSinDescuento(m.getNetoSinDescuento())
                .descuento(m.getDescuento()).neto(m.getNeto()).importe(m.getImporte()).cancelado(m.getCancelado())
                .fechaContable(m.getFechaContable()).ordenContable(m.getOrdenContable()).concepto(m.getConcepto())
                .fechaAnulacion(m.getFechaAnulacion()).conCargo(m.getConCargo()).solicitaFactura(m.getSolicitaFactura())
                .geograficaId(m.getGeograficaId()).build();
    }

    @Override
    public ProveedorMovimientoOrdenPago findLastOrdenPago(Integer prefijo) {
        var m = useCase.findLastOrdenPago(prefijo);
        if (m == null) return null;
        return ProveedorMovimientoOrdenPago.builder().proveedorMovimientoId(m.getProveedorMovimientoId())
                .proveedorId(m.getProveedorId()).nombreBeneficiario(m.getNombreBeneficiario())
                .comprobanteId(m.getComprobanteId()).fechaComprobante(m.getFechaComprobante())
                .fechaVencimiento(m.getFechaVencimiento()).prefijo(m.getPrefijo())
                .numeroComprobante(m.getNumeroComprobante()).netoSinDescuento(m.getNetoSinDescuento())
                .descuento(m.getDescuento()).neto(m.getNeto()).importe(m.getImporte()).cancelado(m.getCancelado())
                .fechaContable(m.getFechaContable()).ordenContable(m.getOrdenContable()).concepto(m.getConcepto())
                .fechaAnulacion(m.getFechaAnulacion()).conCargo(m.getConCargo()).solicitaFactura(m.getSolicitaFactura())
                .geograficaId(m.getGeograficaId()).build();
    }

    @Override
    public ProveedorMovimientoOrdenPago addOrdenPago(Integer ejercicioId, Integer anho, Integer mes,
                                                     OffsetDateTime fechaPago, Long numeroComprobante) {
        var m = useCase.registrarOrdenPago(ejercicioId, anho, mes, fechaPago, numeroComprobante);
        if (m == null) return null;
        return ProveedorMovimientoOrdenPago.builder().proveedorMovimientoId(m.getProveedorMovimientoId())
                .proveedorId(m.getProveedorId()).nombreBeneficiario(m.getNombreBeneficiario())
                .comprobanteId(m.getComprobanteId()).fechaComprobante(m.getFechaComprobante())
                .fechaVencimiento(m.getFechaVencimiento()).prefijo(m.getPrefijo())
                .numeroComprobante(m.getNumeroComprobante()).netoSinDescuento(m.getNetoSinDescuento())
                .descuento(m.getDescuento()).neto(m.getNeto()).importe(m.getImporte()).cancelado(m.getCancelado())
                .fechaContable(m.getFechaContable()).ordenContable(m.getOrdenContable()).concepto(m.getConcepto())
                .fechaAnulacion(m.getFechaAnulacion()).conCargo(m.getConCargo()).solicitaFactura(m.getSolicitaFactura())
                .geograficaId(m.getGeograficaId()).build();
    }
}
