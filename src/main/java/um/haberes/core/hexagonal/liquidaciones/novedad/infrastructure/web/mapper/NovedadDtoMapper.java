package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.mapper;

import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.dto.PersonaResponse;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.dto.DependenciaResponse;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.dto.FacultadDependenciaResponse;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.dto.GeograficaDependenciaResponse;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.AfipConceptoNovedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.CodigoNovedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.dto.AfipConceptoSueldoNovedadResponse;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.dto.CodigoNovedadResponse;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.dto.NovedadRequest;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.dto.NovedadResponse;

@Component
public class NovedadDtoMapper {

    public Novedad toDomain(NovedadRequest request) {
        if (request == null) {
            return null;
        }
        Novedad.NovedadBuilder builder = Novedad.builder()
                .legajoId(request.getLegajoId())
                .anho(request.getAnho())
                .mes(request.getMes())
                .codigoId(request.getCodigoId())
                .dependenciaId(request.getDependenciaId())
                .observaciones(request.getObservaciones())
                .importado(request.getImportado())
                .novedadUploadId(request.getNovedadUploadId());
        if (request.getImporte() != null) {
            builder.importe(request.getImporte());
        }
        if (request.getValue() != null) {
            builder.value(request.getValue());
        }
        return builder.build();
    }

    public NovedadResponse toResponse(Novedad domain) {
        if (domain == null) {
            return null;
        }
        return NovedadResponse.builder()
                .novedadId(domain.getNovedadId())
                .legajoId(domain.getLegajoId())
                .anho(domain.getAnho())
                .mes(domain.getMes())
                .codigoId(domain.getCodigoId())
                .dependenciaId(domain.getDependenciaId())
                .importe(domain.getImporte())
                .value(domain.getValue())
                .observaciones(domain.getObservaciones())
                .importado(domain.getImportado())
                .novedadUploadId(domain.getNovedadUploadId())
                .persona(toPersonaResponse(domain))
                .codigo(toCodigoResponse(domain.getCodigo()))
                .dependencia(toDependenciaResponse(domain))
                .build();
    }

    private PersonaResponse toPersonaResponse(Novedad domain) {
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

    private DependenciaResponse toDependenciaResponse(Novedad domain) {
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

    private CodigoNovedadResponse toCodigoResponse(CodigoNovedad c) {
        if (c == null) {
            return null;
        }
        return CodigoNovedadResponse.builder()
                .codigoId(c.getCodigoId()).nombre(c.getNombre()).docente(c.getDocente())
                .noDocente(c.getNoDocente()).transferible(c.getTransferible())
                .afipConceptoSueldoIdPrimerSemestre(c.getAfipConceptoSueldoIdPrimerSemestre())
                .afipConceptoSueldoIdSegundoSemestre(c.getAfipConceptoSueldoIdSegundoSemestre())
                .afipConceptoSueldoPrimerSemestre(toAfip(c.getAfipConceptoSueldoPrimerSemestre()))
                .afipConceptoSueldoSegundoSemestre(toAfip(c.getAfipConceptoSueldoSegundoSemestre()))
                .build();
    }

    private AfipConceptoSueldoNovedadResponse toAfip(AfipConceptoNovedad a) {
        if (a == null) {
            return null;
        }
        return AfipConceptoSueldoNovedadResponse.builder()
                .afipConceptoSueldoId(a.getAfipConceptoSueldoId()).descripcion(a.getDescripcion())
                .asignado(a.getAsignado()).build();
    }
}
