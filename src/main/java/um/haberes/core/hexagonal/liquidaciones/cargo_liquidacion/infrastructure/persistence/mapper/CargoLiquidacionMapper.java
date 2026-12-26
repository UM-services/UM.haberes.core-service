package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.DependenciaResumen;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.FacultadResumen;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.PersonaResumen;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.persistence.entity.CargoLiquidacionEntity;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriaByCategoriaIdUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class CargoLiquidacionMapper {

    private final GetPersonaByLegajoUseCase personaUseCase;
    private final GetDependenciaByIdUseCase dependenciaUseCase;
    private final GetCategoriaByCategoriaIdUseCase categoriaUseCase;

    public CargoLiquidacionEntity toEntity(CargoLiquidacion domain) {
        if (domain == null) return null;
        CargoLiquidacionEntity entity = new CargoLiquidacionEntity();
        entity.setCargoLiquidacionId(domain.getCargoLiquidacionId());
        entity.setLegajoId(domain.getLegajoId());
        entity.setAnho(domain.getAnho());
        entity.setMes(domain.getMes());
        entity.setDependenciaId(domain.getDependenciaId());
        entity.setFechaDesde(domain.getFechaDesde());
        entity.setFechaHasta(domain.getFechaHasta());
        entity.setCategoriaId(domain.getCategoriaId());
        if (domain.getCategoriaNombre() != null) entity.setCategoriaNombre(domain.getCategoriaNombre());
        if (domain.getCategoriaBasico() != null) entity.setCategoriaBasico(domain.getCategoriaBasico());
        if (domain.getEstadoDocente() != null) entity.setEstadoDocente(domain.getEstadoDocente());
        if (domain.getHorasJornada() != null) entity.setHorasJornada(domain.getHorasJornada());
        entity.setJornada(domain.getJornada());
        entity.setPresentismo(domain.getPresentismo());
        entity.setSituacion(domain.getSituacion());
        return entity;
    }

    public CargoLiquidacion toDomain(CargoLiquidacionEntity entity) {
        if (entity == null) return null;
        var pOwner = entity.getLegajoId() == null ? null
                : personaUseCase.getPersonaByLegajo(entity.getLegajoId()).orElse(null);
        var dOwner = entity.getDependenciaId() == null ? null
                : dependenciaUseCase.getDependenciaById(entity.getDependenciaId()).orElse(null);
        var cOwner = entity.getCategoriaId() == null ? null
                : categoriaUseCase.getCategoriaByCategoriaId(entity.getCategoriaId()).orElse(null);
        return toDomain(entity, pOwner, dOwner, cOwner);
    }

    public CargoLiquidacion toDomain(CargoLiquidacionEntity entity,
            um.haberes.core.hexagonal.personas.persona.domain.model.Persona pOwner,
            um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia dOwner,
            um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria cOwner) {
        if (entity == null) return null;
        PersonaResumen persona = null;
        if (pOwner != null) {
            var d = pOwner.getDependencia();
            DependenciaResumen dr = null;
            if (d != null) {
                var f = d.getFacultad(); var g = d.getGeografica();
                dr = DependenciaResumen.builder().dependenciaId(d.getDependenciaId()).nombre(d.getNombre())
                        .acronimo(d.getAcronimo()).facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                        .facultad(f == null ? null : FacultadResumen.builder().facultadId(f.getFacultadId())
                                .nombre(f.getNombre()).reducido(f.getReducido()).server(f.getServer())
                                .backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                                .dbName(f.getDbName()).dsn(f.getDsn()).build())
                        .geografica(g == null ? null : GeograficaResumen.builder().geograficaId(g.getGeograficaId())
                                .nombre(g.getNombre()).reducido(g.getReducido()).desarraigo(g.getDesarraigo())
                                .geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build()).build();
            }
            persona = PersonaResumen.builder().legajoId(pOwner.getLegajoId()).documento(pOwner.getDocumento())
                    .apellido(pOwner.getApellido()).nombre(pOwner.getNombre()).nacimiento(pOwner.getNacimiento())
                    .altaDocente(pOwner.getAltaDocente()).ajusteDocente(pOwner.getAjusteDocente())
                    .altaAdministrativa(pOwner.getAltaAdministrativa()).ajusteAdministrativo(pOwner.getAjusteAdministrativo())
                    .altaEtec(pOwner.getAltaEtec()).estadoCivil(pOwner.getEstadoCivil()).situacionId(pOwner.getSituacionId())
                    .reemplazoDesarraigo(pOwner.getReemplazoDesarraigo()).mitadDesarraigo(pOwner.getMitadDesarraigo())
                    .cuil(pOwner.getCuil()).posgrado(pOwner.getPosgrado()).estado(pOwner.getEstado())
                    .liquida(pOwner.getLiquida()).estadoAfip(pOwner.getEstadoAfip()).dependenciaId(pOwner.getDependenciaId())
                    .dependencia(dr).salida(pOwner.getSalida()).obraSocial(pOwner.getObraSocial())
                    .actividadAfip(pOwner.getActividadAfip()).localidadAfip(pOwner.getLocalidadAfip())
                    .situacionAfip(pOwner.getSituacionAfip()).modeloContratacionAfip(pOwner.getModeloContratacionAfip()).build();
        }
        CargoLiquidacion.DependenciaDatos dependencia = null;
        if (dOwner != null) {
            var f = dOwner.getFacultad(); var g = dOwner.getGeografica();
            dependencia = CargoLiquidacion.DependenciaDatos.builder().dependenciaId(dOwner.getDependenciaId())
                    .nombre(dOwner.getNombre()).acronimo(dOwner.getAcronimo()).facultadId(dOwner.getFacultadId())
                    .geograficaId(dOwner.getGeograficaId())
                    .facultad(f == null ? null : CargoLiquidacion.FacultadDatos.builder().facultadId(f.getFacultadId())
                            .nombre(f.getNombre()).reducido(f.getReducido()).server(f.getServer())
                            .backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                            .dbName(f.getDbName()).dsn(f.getDsn()).build())
                    .geografica(g == null ? null : CargoLiquidacion.GeograficaDatos.builder().geograficaId(g.getGeograficaId())
                            .nombre(g.getNombre()).reducido(g.getReducido()).desarraigo(g.getDesarraigo())
                            .geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build()).build();
        }
        CategoriaLiquidacion categoria = cOwner == null ? null : CategoriaLiquidacion.builder()
                .categoriaId(cOwner.getCategoriaId()).nombre(cOwner.getNombre()).basico(cOwner.getBasico())
                .docente(cOwner.getDocente()).noDocente(cOwner.getNoDocente()).liquidaPorHora(cOwner.getLiquidaPorHora())
                .estadoDocente(cOwner.getEstadoDocente()).puntos(cOwner.getPuntos()).etecHoras(cOwner.getEtecHoras()).build();
        CargoLiquidacion.CargoLiquidacionBuilder builder = CargoLiquidacion.builder()
                .cargoLiquidacionId(entity.getCargoLiquidacionId()).legajoId(entity.getLegajoId())
                .anho(entity.getAnho()).mes(entity.getMes()).dependenciaId(entity.getDependenciaId())
                .fechaDesde(entity.getFechaDesde()).fechaHasta(entity.getFechaHasta())
                .categoriaId(entity.getCategoriaId()).jornada(entity.getJornada())
                .presentismo(entity.getPresentismo()).situacion(entity.getSituacion())
                .persona(persona).dependencia(dependencia).categoria(categoria);
        if (entity.getCategoriaNombre() != null) builder.categoriaNombre(entity.getCategoriaNombre());
        if (entity.getCategoriaBasico() != null) builder.categoriaBasico(entity.getCategoriaBasico());
        if (entity.getEstadoDocente() != null) builder.estadoDocente(entity.getEstadoDocente());
        if (entity.getHorasJornada() != null) builder.horasJornada(entity.getHorasJornada());
        return builder.build();
    }
}
