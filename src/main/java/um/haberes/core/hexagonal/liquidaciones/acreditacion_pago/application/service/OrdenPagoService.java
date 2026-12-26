package um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.application.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.application.exception.AcreditacionPagoException;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.AcreditacionPago;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.EjercicioOrdenPago;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.OrdenPagoRequest;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model.ProveedorMovimientoOrdenPago;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.in.GenerarOrdenPagoBancarioUseCase;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.out.EjercicioOrdenPagoGateway;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.out.ProveedorMovimientoOrdenPagoGateway;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrdenPagoService implements GenerarOrdenPagoBancarioUseCase {
    private static final Integer COMPROBANTE_ID_ORDEN_PAGO = 6;
    private final EjercicioOrdenPagoGateway ejercicioGateway;
    private final AcreditacionPagoService acreditacionPagoService;
    private final ProveedorMovimientoOrdenPagoGateway proveedorMovimientoGateway;

    public Boolean generateOrdenPago(OrdenPagoRequest request) {
        return generarOrdenPago(request.getAnho(), request.getMes(), request.getFechaPago(),
                request.getTotalSantander(), request.getTotalOtrosBancos(), request.isIndividual(), request.getPrefijo());
    }

    @Override
    @Transactional
    public Boolean generarOrdenPago(Integer anho, Integer mes, OffsetDateTime fechaPago, BigDecimal totalSantander,
                                    BigDecimal totalOtrosBancos, boolean individual, Integer prefijo) {
        if (individual) return true;
        EjercicioOrdenPago ejercicio = ejercicioGateway.findByFecha(fechaPago);
        AcreditacionPago acreditacionPago = null;
        ProveedorMovimientoOrdenPago movimiento = null;
        try {
            acreditacionPago = acreditacionPagoService.findByUnique(anho, mes, fechaPago);
            if (acreditacionPago.getNumeroComprobantePago() != null && acreditacionPago.getNumeroComprobantePago() > 0) {
                movimiento = findOrdenPago(acreditacionPago.getPuntoVentaPago(), acreditacionPago.getNumeroComprobantePago());
            }
        } catch (AcreditacionPagoException e) {
            log.debug("Sin acreditación de pago para {}/{}", mes, anho);
        }
        if (movimiento == null) {
            long numeroComprobante = 1L;
            try {
                ProveedorMovimientoOrdenPago ultimo = proveedorMovimientoGateway
                        .findLastOrdenPago(prefijo != null ? prefijo : ejercicio.getEjercicioId());
                if (ultimo != null) numeroComprobante = ultimo.getNumeroComprobante() + 1;
            } catch (RuntimeException e) {
                log.warn("No se pudo obtener la última orden de pago del ejercicio {}: {}", ejercicio.getEjercicioId(), e.getMessage());
            }
            movimiento = proveedorMovimientoGateway.addOrdenPago(ejercicio.getEjercicioId(), anho, mes, fechaPago, numeroComprobante);
        }
        if (acreditacionPago == null) {
            acreditacionPago = AcreditacionPago.builder().anho(anho).mes(mes).fechaPago(fechaPago)
                    .totalSantander(BigDecimal.ZERO).totalOtrosBancos(BigDecimal.ZERO).build();
        }
        acreditacionPago.setComprobanteIdPago(movimiento.getComprobanteId());
        acreditacionPago.setPuntoVentaPago(movimiento.getPrefijo());
        acreditacionPago.setNumeroComprobantePago(movimiento.getNumeroComprobante());
        if (positivo(totalSantander)) acreditacionPago.setTotalSantander(totalSantander);
        if (positivo(totalOtrosBancos)) acreditacionPago.setTotalOtrosBancos(totalOtrosBancos);
        if (acreditacionPago.getAcreditacionPagoId() == null) acreditacionPagoService.add(acreditacionPago);
        else acreditacionPagoService.update(acreditacionPago, acreditacionPago.getAcreditacionPagoId());
        return true;
    }

    private ProveedorMovimientoOrdenPago findOrdenPago(Integer puntoVenta, Long numeroComprobante) {
        try {
            return proveedorMovimientoGateway.findByOrdenPago(puntoVenta, numeroComprobante);
        } catch (RuntimeException e) {
            log.warn("No se pudo recuperar la orden de pago {}-{}: {}", puntoVenta, numeroComprobante, e.getMessage());
            return null;
        }
    }

    private static boolean positivo(BigDecimal valor) {
        return valor != null && valor.compareTo(BigDecimal.ZERO) > 0;
    }
}
