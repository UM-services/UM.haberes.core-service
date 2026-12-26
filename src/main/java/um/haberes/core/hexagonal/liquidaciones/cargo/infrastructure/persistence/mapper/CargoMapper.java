package um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.Cargo;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.CategoriaResumen;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.DependenciaResumen;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.FacultadResumen;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.liquidaciones.cargo.domain.model.PersonaResumen;
import um.haberes.core.hexagonal.liquidaciones.cargo.infrastructure.persistence.entity.CargoEntity;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriaByCategoriaIdUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class CargoMapper {

    private final GetPersonaByLegajoUseCase personaUseCase;
    private final GetDependenciaByIdUseCase dependenciaUseCase;
    private final GetCategoriaByCategoriaIdUseCase categoriaUseCase;

    public CargoEntity toEntity(Cargo domain) {
        if (domain == null) return null;
        CargoEntity entity = new CargoEntity();
        entity.setCargoId(domain.getCargoId());
        entity.setLegajoId(domain.getLegajoId());
        entity.setFechaAlta(domain.getFechaAlta());
        entity.setFechaBaja(domain.getFechaBaja());
        entity.setDependenciaId(domain.getDependenciaId());
        entity.setCategoriaId(domain.getCategoriaId());
        entity.setJornada(domain.getJornada());
        entity.setPresentismo(domain.getPresentismo());
        if (domain.getHorasJornada() != null) entity.setHorasJornada(domain.getHorasJornada());
        return entity;
    }

    public Cargo toDomain(CargoEntity entity) {
        if (entity == null) return null;
        var personaOwner = entity.getLegajoId() == null ? null
                : personaUseCase.getPersonaByLegajo(entity.getLegajoId()).orElse(null);
        var dependenciaOwner = entity.getDependenciaId() == null ? null
                : dependenciaUseCase.getDependenciaById(entity.getDependenciaId()).orElse(null);
        var categoriaOwner = entity.getCategoriaId() == null ? null
                : categoriaUseCase.getCategoriaByCategoriaId(entity.getCategoriaId()).orElse(null);
        Cargo.CargoBuilder builder = Cargo.builder()
                .cargoId(entity.getCargoId()).legajoId(entity.getLegajoId())
                .fechaAlta(entity.getFechaAlta()).fechaBaja(entity.getFechaBaja())
                .dependenciaId(entity.getDependenciaId()).categoriaId(entity.getCategoriaId())
                .jornada(entity.getJornada()).presentismo(entity.getPresentismo())
                .persona(toPersona(personaOwner))
                .dependencia(toDependencia(dependenciaOwner))
                .categoria(toCategoria(categoriaOwner));
        if (entity.getHorasJornada() != null) builder.horasJornada(entity.getHorasJornada());
        return builder.build();
    }

    static CategoriaResumen toCategoria(Object object) {
        if (object == null) return null;
        var c = (um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria) object;
        return CategoriaResumen.builder().categoriaId(c.getCategoriaId()).nombre(c.getNombre())
                .basico(c.getBasico()).docente(c.getDocente()).noDocente(c.getNoDocente())
                .liquidaPorHora(c.getLiquidaPorHora()).estadoDocente(c.getEstadoDocente())
                .puntos(c.getPuntos()).etecHoras(c.getEtecHoras()).build();
    }

    private DependenciaResumen toDependencia(Object object) {
        if (object == null) return null;
        var d = (um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia) object;
        var f = d.getFacultad(); var g = d.getGeografica();
        return DependenciaResumen.builder().dependenciaId(d.getDependenciaId()).nombre(d.getNombre())
                .acronimo(d.getAcronimo()).facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                .facultad(f == null ? null : FacultadResumen.builder().facultadId(f.getFacultadId())
                        .nombre(f.getNombre()).reducido(f.getReducido()).server(f.getServer())
                        .backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                        .dbName(f.getDbName()).dsn(f.getDsn()).build())
                .geografica(g == null ? null : GeograficaResumen.builder().geograficaId(g.getGeograficaId())
                        .nombre(g.getNombre()).reducido(g.getReducido()).desarraigo(g.getDesarraigo())
                        .geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build())
                .build();
    }

    private PersonaResumen toPersona(Object object) {
        if (object == null) return null;
        var p = (um.haberes.core.hexagonal.personas.persona.domain.model.Persona) object;
        var d = p.getDependencia();
        DependenciaResumen dependencia = null;
        if (d != null) {
            var f = d.getFacultad(); var g = d.getGeografica();
            dependencia = DependenciaResumen.builder().dependenciaId(d.getDependenciaId()).nombre(d.getNombre())
                    .acronimo(d.getAcronimo()).facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                    .facultad(f == null ? null : FacultadResumen.builder().facultadId(f.getFacultadId())
                            .nombre(f.getNombre()).reducido(f.getReducido()).server(f.getServer())
                            .backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                            .dbName(f.getDbName()).dsn(f.getDsn()).build())
                    .geografica(g == null ? null : GeograficaResumen.builder().geograficaId(g.getGeograficaId())
                            .nombre(g.getNombre()).reducido(g.getReducido()).desarraigo(g.getDesarraigo())
                            .geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build())
                    .build();
        }
        return PersonaResumen.builder().legajoId(p.getLegajoId()).documento(p.getDocumento())
                .apellido(p.getApellido()).nombre(p.getNombre()).nacimiento(p.getNacimiento())
                .altaDocente(p.getAltaDocente()).ajusteDocente(p.getAjusteDocente())
                .altaAdministrativa(p.getAltaAdministrativa()).ajusteAdministrativo(p.getAjusteAdministrativo())
                .altaEtec(p.getAltaEtec()).estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo()).mitadDesarraigo(p.getMitadDesarraigo())
                .cuil(p.getCuil()).posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida())
                .estadoAfip(p.getEstadoAfip()).dependenciaId(p.getDependenciaId()).dependencia(dependencia)
                .salida(p.getSalida()).obraSocial(p.getObraSocial()).actividadAfip(p.getActividadAfip())
                .localidadAfip(p.getLocalidadAfip()).situacionAfip(p.getSituacionAfip())
                .modeloContratacionAfip(p.getModeloContratacionAfip()).build();
    }
}
