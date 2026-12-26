package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.web.mapper;

import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.web.dto.PersonaResponse;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.web.dto.CategoriaResponse;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.web.dto.DependenciaResponse;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.web.dto.FacultadDependenciaResponse;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.web.dto.GeograficaDependenciaResponse;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.web.dto.CargoLiquidacionPeriodoResponse;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.web.dto.CargoLiquidacionRequest;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.web.dto.CargoLiquidacionResponse;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionPeriodoView;

@Component
public class CargoLiquidacionDtoMapper {

    public CargoLiquidacion toDomain(CargoLiquidacionRequest request) {
        if (request == null) {
            return null;
        }
        CargoLiquidacion.CargoLiquidacionBuilder builder = CargoLiquidacion.builder()
                .legajoId(request.getLegajoId())
                .anho(request.getAnho())
                .mes(request.getMes())
                .dependenciaId(request.getDependenciaId())
                .fechaDesde(request.getFechaDesde())
                .fechaHasta(request.getFechaHasta())
                .categoriaId(request.getCategoriaId())
                .jornada(request.getJornada())
                .presentismo(request.getPresentismo())
                .situacion(request.getSituacion());
        if (request.getCategoriaNombre() != null) {
            builder.categoriaNombre(request.getCategoriaNombre());
        }
        if (request.getCategoriaBasico() != null) {
            builder.categoriaBasico(request.getCategoriaBasico());
        }
        if (request.getEstadoDocente() != null) {
            builder.estadoDocente(request.getEstadoDocente());
        }
        if (request.getHorasJornada() != null) {
            builder.horasJornada(request.getHorasJornada());
        }
        return builder.build();
    }

    public CargoLiquidacionResponse toResponse(CargoLiquidacion domain) {
        if (domain == null) {
            return null;
        }
        return CargoLiquidacionResponse.builder()
                .cargoLiquidacionId(domain.getCargoLiquidacionId())
                .legajoId(domain.getLegajoId())
                .persona(toPersonaResponse(domain))
                .anho(domain.getAnho())
                .mes(domain.getMes())
                .dependenciaId(domain.getDependenciaId())
                .dependencia(toDependenciaResponse(domain))
                .fechaDesde(domain.getFechaDesde())
                .fechaHasta(domain.getFechaHasta())
                .categoriaId(domain.getCategoriaId())
                .categoriaNombre(domain.getCategoriaNombre())
                .categoriaBasico(domain.getCategoriaBasico())
                .categoria(toCategoriaResponse(domain.getCategoria()))
                .estadoDocente(domain.getEstadoDocente())
                .horasJornada(domain.getHorasJornada())
                .jornada(domain.getJornada())
                .presentismo(domain.getPresentismo())
                .situacion(domain.getSituacion())
                .build();
    }

    public CargoLiquidacionPeriodoResponse toPeriodoResponse(CargoLiquidacionPeriodoView view) {
        if (view == null) {
            return null;
        }
        return CargoLiquidacionPeriodoResponse.builder()
                .cargoLiquidacionId(view.getCargoLiquidacionId())
                .legajoId(view.getLegajoId())
                .anho(view.getAnho())
                .mes(view.getMes())
                .dependenciaId(view.getDependenciaId())
                .fechaDesde(view.getFechaDesde())
                .fechaHasta(view.getFechaHasta())
                .categoriaId(view.getCategoriaId())
                .categoriaNombre(view.getCategoriaNombre())
                .categoriaBasico(view.getCategoriaBasico())
                .jornada(view.getJornada())
                .presentismo(view.getPresentismo())
                .asignacionEspecialPermanente(view.getAsignacionEspecialPermanente())
                .situacion(view.getSituacion())
                .periodo(view.getPeriodo())
                .build();
    }

    private CategoriaResponse toCategoriaResponse(CategoriaLiquidacion categoria) {
        if (categoria == null) return null;
        return CategoriaResponse.builder().categoriaId(categoria.getCategoriaId())
                .nombre(categoria.getNombre()).basico(categoria.getBasico())
                .docente(categoria.getDocente()).noDocente(categoria.getNoDocente())
                .liquidaPorHora(categoria.getLiquidaPorHora()).estadoDocente(categoria.getEstadoDocente())
                .puntos(categoria.getPuntos()).etecHoras(categoria.getEtecHoras()).build();
    }

    private PersonaResponse toPersonaResponse(CargoLiquidacion domain) {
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

    private DependenciaResponse toDependenciaResponse(CargoLiquidacion domain) {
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
