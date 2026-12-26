package um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.web.mapper;

import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.web.dto.PersonaResponse;
import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.web.dto.DependenciaResponse;
import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.web.dto.FacultadDependenciaResponse;
import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.web.dto.GeograficaDependenciaResponse;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.Cargo;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.CategoriaResumen;
import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.web.dto.CargoRequest;
import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.web.dto.CategoriaResponse;
import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.web.dto.CargoResponse;

@Component
public class CargoDtoMapper {

    public Cargo toDomain(CargoRequest request) {
        if (request == null) {
            return null;
        }
        Cargo.CargoBuilder builder = Cargo.builder()
                .legajoId(request.getLegajoId())
                .fechaAlta(request.getFechaAlta())
                .fechaBaja(request.getFechaBaja())
                .dependenciaId(request.getDependenciaId())
                .categoriaId(request.getCategoriaId())
                .jornada(request.getJornada())
                .presentismo(request.getPresentismo());
        if (request.getHorasJornada() != null) {
            builder.horasJornada(request.getHorasJornada());
        }
        return builder.build();
    }

    public CargoResponse toResponse(Cargo domain) {
        if (domain == null) {
            return null;
        }
        return CargoResponse.builder()
                .cargoId(domain.getCargoId())
                .legajoId(domain.getLegajoId())
                .fechaAlta(domain.getFechaAlta())
                .fechaBaja(domain.getFechaBaja())
                .dependenciaId(domain.getDependenciaId())
                .categoriaId(domain.getCategoriaId())
                .jornada(domain.getJornada())
                .presentismo(domain.getPresentismo())
                .horasJornada(domain.getHorasJornada())
                .persona(toPersonaResponse(domain))
                .dependencia(toDependenciaResponse(domain))
                .categoria(toCategoriaResponse(domain.getCategoria()))
                .dependenciaNombre(domain.getDependencia() != null ? domain.getDependencia().getNombre() : null)
                .categoriaNombre(domain.getCategoria() != null ? domain.getCategoria().getNombre() : null)
                .personaApellido(domain.getPersona() != null ? domain.getPersona().getApellido() : null)
                .personaNombre(domain.getPersona() != null ? domain.getPersona().getNombre() : null)
                .build();
    }

    private CategoriaResponse toCategoriaResponse(CategoriaResumen categoria) {
        if (categoria == null) {
            return null;
        }
        return CategoriaResponse.builder()
                .categoriaId(categoria.getCategoriaId())
                .nombre(categoria.getNombre())
                .basico(categoria.getBasico())
                .docente(categoria.getDocente())
                .noDocente(categoria.getNoDocente())
                .liquidaPorHora(categoria.getLiquidaPorHora())
                .estadoDocente(categoria.getEstadoDocente())
                .puntos(categoria.getPuntos())
                .etecHoras(categoria.getEtecHoras())
                .build();
    }

    private PersonaResponse toPersonaResponse(Cargo domain) {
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

    private DependenciaResponse toDependenciaResponse(Cargo domain) {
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
