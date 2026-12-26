package um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.web.mapper;

import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.web.dto.PersonaResponse;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.web.dto.DependenciaResponse;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.web.dto.FacultadDependenciaResponse;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.web.dto.GeograficaDependenciaResponse;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.LiquidacionPeriodoForward;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.web.dto.LiquidacionPeriodoResponse;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.web.dto.LiquidacionRequest;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.web.dto.LiquidacionResponse;

@Component
@RequiredArgsConstructor
public class LiquidacionDtoMapper {


    public Liquidacion toDomain(LiquidacionRequest request) {
        if (request == null) {
            return null;
        }
        Liquidacion.LiquidacionBuilder builder = Liquidacion.builder()
                .liquidacionId(request.getLiquidacionId())
                .legajoId(request.getLegajoId())
                .anho(request.getAnho())
                .mes(request.getMes())
                .fechaLiquidacion(request.getFechaLiquidacion())
                .fechaAcreditacion(request.getFechaAcreditacion())
                .dependenciaId(request.getDependenciaId())
                .salida(request.getSalida());
        if (request.getTotalRemunerativo() != null) {
            builder.totalRemunerativo(request.getTotalRemunerativo());
        }
        if (request.getTotalNoRemunerativo() != null) {
            builder.totalNoRemunerativo(request.getTotalNoRemunerativo());
        }
        if (request.getTotalDeduccion() != null) {
            builder.totalDeduccion(request.getTotalDeduccion());
        }
        if (request.getTotalNeto() != null) {
            builder.totalNeto(request.getTotalNeto());
        }
        if (request.getBloqueado() != null) {
            builder.bloqueado(request.getBloqueado());
        }
        if (request.getEstado() != null) {
            builder.estado(request.getEstado());
        }
        if (request.getLiquida() != null) {
            builder.liquida(request.getLiquida());
        }
        return builder.build();
    }

    public LiquidacionResponse toResponse(Liquidacion domain) {
        if (domain == null) {
            return null;
        }
        return LiquidacionResponse.builder()
                .liquidacionId(domain.getLiquidacionId())
                .legajoId(domain.getLegajoId())
                .anho(domain.getAnho())
                .mes(domain.getMes())
                .fechaLiquidacion(domain.getFechaLiquidacion())
                .fechaAcreditacion(domain.getFechaAcreditacion())
                .dependenciaId(domain.getDependenciaId())
                .salida(domain.getSalida())
                .totalRemunerativo(domain.getTotalRemunerativo())
                .totalNoRemunerativo(domain.getTotalNoRemunerativo())
                .totalDeduccion(domain.getTotalDeduccion())
                .totalNeto(domain.getTotalNeto())
                .bloqueado(domain.getBloqueado())
                .estado(domain.getEstado())
                .liquida(domain.getLiquida())
                .persona(toPersonaResponse(domain))
                .dependencia(toDependenciaResponse(domain))
                .key(domain.key())
                .build();
    }

    public LiquidacionPeriodoResponse toPeriodoResponse(LiquidacionPeriodoForward domain) {
        if (domain == null) {
            return null;
        }
        return LiquidacionPeriodoResponse.builder()
                .liquidacionId(domain.getLiquidacionId())
                .legajoId(domain.getLegajoId())
                .anho(domain.getAnho())
                .mes(domain.getMes())
                .fechaLiquidacion(domain.getFechaLiquidacion())
                .dependenciaId(domain.getDependenciaId())
                .salida(domain.getSalida())
                .totalRemunerativo(domain.getTotalRemunerativo())
                .totalNoRemunerativo(domain.getTotalNoRemunerativo())
                .totalDeduccion(domain.getTotalDeduccion())
                .totalNeto(domain.getTotalNeto())
                .bloqueado(domain.getBloqueado())
                .periodo(domain.getPeriodo())
                .build();
    }

    private PersonaResponse toPersonaResponse(Liquidacion domain) {
        var p = domain.getPersona();
        if (p == null) {
            return null;
        }
        var d = p.getDependencia();
        var f = d == null ? null : d.getFacultad();
        var g = d == null ? null : d.getGeografica();
        DependenciaResponse dependencia = d == null ? null : DependenciaResponse.builder()
                .dependenciaId(d.getDependenciaId())
                .nombre(d.getNombre())
                .acronimo(d.getAcronimo())
                .facultadId(d.getFacultadId())
                .geograficaId(d.getGeograficaId())
                .facultad(f == null ? null : FacultadDependenciaResponse.builder()
                        .facultadId(f.getFacultadId())
                        .nombre(f.getNombre())
                        .reducido(f.getReducido())
                        .server(f.getServer())
                        .backendServer(f.getBackendServer())
                        .backendPort(f.getBackendPort())
                        .dbName(f.getDbName())
                        .dsn(f.getDsn())
                        .build())
                .geografica(g == null ? null : GeograficaDependenciaResponse.builder()
                        .geograficaId(g.getGeograficaId())
                        .nombre(g.getNombre())
                        .reducido(g.getReducido())
                        .desarraigo(g.getDesarraigo())
                        .geograficaIdReemplazo(g.getGeograficaIdReemplazo())
                        .build())
                .build();
        return PersonaResponse.builder()
                .legajoId(p.getLegajoId())
                .documento(p.getDocumento())
                .apellido(p.getApellido())
                .nombre(p.getNombre())
                .nacimiento(p.getNacimiento())
                .altaDocente(p.getAltaDocente())
                .ajusteDocente(p.getAjusteDocente())
                .altaAdministrativa(p.getAltaAdministrativa())
                .ajusteAdministrativo(p.getAjusteAdministrativo())
                .altaEtec(p.getAltaEtec())
                .estadoCivil(p.getEstadoCivil())
                .situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo())
                .mitadDesarraigo(p.getMitadDesarraigo())
                .cuil(p.getCuil())
                .posgrado(p.getPosgrado())
                .estado(p.getEstado())
                .liquida(p.getLiquida())
                .estadoAfip(p.getEstadoAfip())
                .dependenciaId(p.getDependenciaId())
                .dependencia(dependencia)
                .salida(p.getSalida())
                .obraSocial(p.getObraSocial())
                .actividadAfip(p.getActividadAfip())
                .localidadAfip(p.getLocalidadAfip())
                .situacionAfip(p.getSituacionAfip())
                .modeloContratacionAfip(p.getModeloContratacionAfip())
                .build();
    }

    private DependenciaResponse toDependenciaResponse(Liquidacion domain) {
        var d = domain.getDependencia();
        if (d == null) {
            return null;
        }
        var f = d.getFacultad();
        var g = d.getGeografica();
        return DependenciaResponse.builder()
                .dependenciaId(d.getDependenciaId())
                .nombre(d.getNombre())
                .acronimo(d.getAcronimo())
                .facultadId(d.getFacultadId())
                .geograficaId(d.getGeograficaId())
                .facultad(f == null ? null : FacultadDependenciaResponse.builder()
                        .facultadId(f.getFacultadId())
                        .nombre(f.getNombre())
                        .reducido(f.getReducido())
                        .server(f.getServer())
                        .backendServer(f.getBackendServer())
                        .backendPort(f.getBackendPort())
                        .dbName(f.getDbName())
                        .dsn(f.getDsn())
                        .build())
                .geografica(g == null ? null : GeograficaDependenciaResponse.builder()
                        .geograficaId(g.getGeograficaId())
                        .nombre(g.getNombre())
                        .reducido(g.getReducido())
                        .desarraigo(g.getDesarraigo())
                        .geograficaIdReemplazo(g.getGeograficaIdReemplazo())
                        .build())
                .build();
    }
}
