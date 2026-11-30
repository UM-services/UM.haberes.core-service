package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.OrdenPagoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ResumenArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.OrdenPagoAcreditacionBancoResponse;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.OrdenPagoAcreditacionOrdenResponse;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.OrdenPagoAcreditacionResponse;

@Component
public class OrdenPagoAcreditacionDtoMapper {

    public OrdenPagoAcreditacionResponse toResponse(OrdenPagoAcreditacion domain) {
        return OrdenPagoAcreditacionResponse.builder()
                .anho(domain.anho())
                .mes(domain.mes())
                .fechaPago(domain.fechaPago())
                .bancos(domain.bancos().stream().map(this::toResponse).toList())
                .orden(OrdenPagoAcreditacionOrdenResponse.builder()
                        .existe(domain.existe())
                        .acreditacionPagoId(domain.acreditacionPagoId())
                        .puntoVenta(domain.puntoVenta())
                        .numeroComprobante(domain.numeroComprobante())
                        .totalSantander(domain.totalSantander())
                        .totalOtrosBancos(domain.totalOtrosBancos())
                        .build())
                .build();
    }

    private OrdenPagoAcreditacionBancoResponse toResponse(ResumenArchivoAcreditacion resumen) {
        return OrdenPagoAcreditacionBancoResponse.builder()
                .banco(resumen.banco() == null ? null : resumen.banco().getCodigo())
                .jobId(resumen.jobId())
                .estado(resumen.estado() == null ? "SIN_ARCHIVO" : resumen.estado().name())
                .cantidad(resumen.cantidad())
                .total(resumen.total())
                .completo(resumen.completo())
                .generadoEn(resumen.generadoEn())
                .build();
    }
}
