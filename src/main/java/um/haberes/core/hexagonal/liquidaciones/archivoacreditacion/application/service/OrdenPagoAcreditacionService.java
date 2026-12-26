package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.AcreditacionPagoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.OrdenPagoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ResumenArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.GenerarOrdenPagoAcreditacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionPagoArchivoGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ArchivoAcreditacionJobRepository;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionBancariaGateway;

/**
 * Genera la orden de pago a partir de los últimos archivos completos del período. Es un proceso
 * separado del archivo: la llamada remota a tesoreria-core queda fuera de la transacción larga.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrdenPagoAcreditacionService implements GenerarOrdenPagoAcreditacionUseCase {

    private final ArchivoAcreditacionJobRepository repository;
    private final AcreditacionPagoArchivoGateway acreditacionPagoGateway;
    private final AcreditacionBancariaGateway acreditacionCrossSlice;

    @Value("${haberes.orden-pago.prefijo:15}")
    private Integer prefijoDefault;

    @Override
    public OrdenPagoAcreditacion estado(Integer anho, Integer mes, LocalDate fechaPago) {
        validar(anho, mes, fechaPago);
        ResumenArchivoAcreditacion santander = resumen(anho, mes, fechaPago, BancoArchivoAcreditacion.SANTANDER);
        ResumenArchivoAcreditacion otros = resumen(anho, mes, fechaPago, BancoArchivoAcreditacion.OTROS_BANCOS);
        AcreditacionPagoView orden = buscarOrden(anho, mes, fechaPago);
        return respuesta(anho, mes, fechaPago, santander, otros, orden);
    }

    @Override
    public OrdenPagoAcreditacion generar(Integer anho, Integer mes, LocalDate fechaPago, boolean forzarParcial) {
        validar(anho, mes, fechaPago);
        Optional<ArchivoAcreditacionJob> santander = repository.findUltimoCompletadoCompleto(anho, mes, fechaPago,
                BancoArchivoAcreditacion.SANTANDER);
        Optional<ArchivoAcreditacionJob> otros = repository.findUltimoCompletadoCompleto(anho, mes, fechaPago,
                BancoArchivoAcreditacion.OTROS_BANCOS);

        if (santander.isEmpty() && otros.isEmpty()) {
            throw new ArchivoAcreditacionException("No hay archivos completos para el período y la fecha indicados");
        }
        if (!forzarParcial && santander.isEmpty()) {
            throw new ArchivoAcreditacionException("Falta el archivo completo de Santander");
        }
        if (!forzarParcial && otros.isEmpty()) {
            throw new ArchivoAcreditacionException("Falta el archivo completo de Otros Bancos");
        }

        OffsetDateTime fecha = fechaPago.atStartOfDay().atOffset(java.time.ZoneOffset.UTC);
        acreditacionCrossSlice.generarOrdenPago(anho, mes, fecha,
                santander.map(ArchivoAcreditacionJob::getTotal).orElse(null),
                otros.map(ArchivoAcreditacionJob::getTotal).orElse(null), false,
                prefijo(anho, mes, fecha));

        AcreditacionPagoView orden = acreditacionPagoGateway.porUnique(anho, mes, fecha)
                .orElseThrow(() -> new ArchivoAcreditacionException(
                        "No se encontró la acreditación de pago generada para el período"));
        return respuesta(anho, mes, fechaPago,
                resumenDe(santander, BancoArchivoAcreditacion.SANTANDER),
                resumenDe(otros, BancoArchivoAcreditacion.OTROS_BANCOS), orden);
    }

    private ResumenArchivoAcreditacion resumen(Integer anho, Integer mes, LocalDate fechaPago,
            BancoArchivoAcreditacion banco) {
        return resumenDe(repository.findUltimoCompletadoCompleto(anho, mes, fechaPago, banco), banco);
    }

    private ResumenArchivoAcreditacion resumenDe(Optional<ArchivoAcreditacionJob> job,
            BancoArchivoAcreditacion banco) {
        return job.map(valor -> new ResumenArchivoAcreditacion(banco, valor.getJobId(), valor.getEstado(),
                valor.getCantidad(), valor.getTotal(), valor.isCompleto(), valor.getFinalizado()))
                .orElseGet(() -> ResumenArchivoAcreditacion.sinArchivo(banco));
    }

    private AcreditacionPagoView buscarOrden(Integer anho, Integer mes, LocalDate fechaPago) {
        return acreditacionPagoGateway.porUnique(anho, mes,
                fechaPago.atStartOfDay().atOffset(java.time.ZoneOffset.UTC)).orElse(null);
    }

    private Integer prefijo(Integer anho, Integer mes, OffsetDateTime fecha) {
        Integer puntoVenta = acreditacionPagoGateway.porUnique(anho, mes, fecha)
                .map(AcreditacionPagoView::getPuntoVentaPago).orElse(null);
        if (puntoVenta != null) {
            return puntoVenta;
        }
        log.debug("Sin acreditación de pago previa para {}/{}; se usa el prefijo {}", mes, anho, prefijoDefault);
        return prefijoDefault;
    }

    private static OrdenPagoAcreditacion respuesta(Integer anho, Integer mes, LocalDate fechaPago,
            ResumenArchivoAcreditacion santander, ResumenArchivoAcreditacion otros, AcreditacionPagoView orden) {
        return new OrdenPagoAcreditacion(anho, mes, fechaPago, List.of(santander, otros), orden != null,
                orden == null ? null : orden.getAcreditacionPagoId(),
                orden == null ? null : orden.getPuntoVentaPago(),
                orden == null ? null : orden.getNumeroComprobantePago(),
                orden == null ? null : orden.getTotalSantander(),
                orden == null ? null : orden.getTotalOtrosBancos());
    }

    private static void validar(Integer anho, Integer mes, LocalDate fechaPago) {
        if (anho == null || mes == null || mes < 1 || mes > 12) {
            throw new IllegalArgumentException("Período inválido");
        }
        if (fechaPago == null) {
            throw new IllegalArgumentException("Debe indicar la fecha de pago");
        }
    }
}
