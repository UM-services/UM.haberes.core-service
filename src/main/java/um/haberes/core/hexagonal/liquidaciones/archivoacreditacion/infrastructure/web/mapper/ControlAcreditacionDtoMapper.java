package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ControlAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ControlAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.ControlAcreditacionRequest;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.ControlAcreditacionResponse;

@Component
public class ControlAcreditacionDtoMapper {

    public ControlAcreditacionFiltro toDomain(ControlAcreditacionRequest request) {
        return ControlAcreditacionFiltro.builder()
                .anho(request.getAnho())
                .mes(request.getMes())
                .fechaPago(request.getFechaPago())
                .salida(request.getSalida() == null ? "T" : request.getSalida())
                .dependenciaId(request.getDependenciaId() == null ? 0 : request.getDependenciaId())
                .codigoId(request.getCodigoId() == null ? 0 : request.getCodigoId())
                .cci(request.getCci() == null ? Boolean.TRUE : request.getCci())
                .build();
    }

    public ControlAcreditacionResponse toResponse(ControlAcreditacion control) {
        return ControlAcreditacionResponse.builder()
                .anho(control.getAnho())
                .mes(control.getMes())
                .filtros(control.getFiltros() == null ? null
                        : ControlAcreditacionResponse.Filtros.builder()
                                .salida(control.getFiltros().getSalida())
                                .dependenciaId(control.getFiltros().getDependenciaId())
                                .codigoId(control.getFiltros().getCodigoId())
                                .cci(control.getFiltros().isCci())
                                .fechaPago(control.getFiltros().getFechaPago())
                                .build())
                .totalGeneral(toResponse(control.getTotalGeneral()))
                .totalExcluidos(toResponse(control.getTotalExcluidos()))
                .cobertura(control.getCobertura() == null ? null
                        : ControlAcreditacionResponse.Cobertura.builder()
                                .completa(control.getCobertura().isCompleta())
                                .diferenciaLegajos(control.getCobertura().getDiferenciaLegajos())
                                .diferenciaImporte(control.getCobertura().getDiferenciaImporte())
                                .build())
                .bancos(control.getBancos() == null ? null : control.getBancos().stream()
                        .map(this::toResponse)
                        .toList())
                .faltantes(control.getFaltantes() == null ? null : control.getFaltantes().stream()
                        .map(this::toResponse)
                        .toList())
                .build();
    }

    private ControlAcreditacionResponse.Resumen toResponse(ControlAcreditacion.Resumen resumen) {
        if (resumen == null) {
            return null;
        }
        return ControlAcreditacionResponse.Resumen.builder()
                .legajos(resumen.getLegajos())
                .importe(resumen.getImporte())
                .build();
    }

    private ControlAcreditacionResponse.Banco toResponse(ControlAcreditacion.Banco banco) {
        return ControlAcreditacionResponse.Banco.builder()
                .banco(banco.getBanco())
                .esperado(toResponse(banco.getEsperado()))
                .generado(banco.getGenerado() == null ? null
                        : ControlAcreditacionResponse.Job.builder()
                                .jobId(banco.getGenerado().getJobId())
                                .estado(banco.getGenerado().getEstado())
                                .completo(banco.getGenerado().isCompleto())
                                .cantidad(banco.getGenerado().getCantidad())
                                .total(banco.getGenerado().getTotal())
                                .fechaPago(banco.getGenerado().getFechaPago())
                                .finalizado(banco.getGenerado().getFinalizado())
                                .nombreArchivo(banco.getGenerado().getNombreArchivo())
                                .build())
                .diferencia(toResponse(banco.getDiferencia()))
                .build();
    }

    private ControlAcreditacionResponse.Faltante toResponse(ControlAcreditacion.Faltante faltante) {
        return ControlAcreditacionResponse.Faltante.builder()
                .legajoId(faltante.getLegajoId())
                .apellidoNombre(faltante.getApellidoNombre())
                .documento(faltante.getDocumento())
                .dependenciaId(faltante.getDependenciaId())
                .salida(faltante.getSalida())
                .importeNeto(faltante.getImporteNeto())
                .motivo(faltante.getMotivo())
                .detalle(faltante.getDetalle())
                .bancoSugerido(faltante.getBancoSugerido())
                .build();
    }
}
