package um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetCodigoByIdUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.AfipConceptoItem;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.CodigoItem;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.DependenciaItem;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.FacultadItemResumen;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.GeograficaItemResumen;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.PersonaItem;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.entity.ItemEntity;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class ItemMapper {

    private final GetPersonaByLegajoUseCase personaUseCase;
    private final GetCodigoByIdUseCase codigoUseCase;

    public ItemEntity toEntity(Item domain) {
        if (domain == null) {
            return null;
        }
        ItemEntity entity = new ItemEntity();
        entity.setItemId(domain.getItemId());
        entity.setLegajoId(domain.getLegajoId());
        if (domain.getAnho() != null) {
            entity.setAnho(domain.getAnho());
        }
        if (domain.getMes() != null) {
            entity.setMes(domain.getMes());
        }
        entity.setCodigoId(domain.getCodigoId());
        if (domain.getCodigoNombre() != null) {
            entity.setCodigoNombre(domain.getCodigoNombre());
        }
        if (domain.getImporte() != null) {
            entity.setImporte(domain.getImporte());
        }
        return entity;
    }

    public Item toDomain(ItemEntity entity) {
        if (entity == null) {
            return null;
        }
        var personaOwner = entity.getLegajoId() == null ? null
                : personaUseCase.getPersonaByLegajo(entity.getLegajoId()).orElse(null);
        var codigoOwner = entity.getCodigoId() == null ? null
                : codigoUseCase.getCodigoById(entity.getCodigoId()).orElse(null);
        return toDomain(entity, personaOwner, codigoOwner);
    }

    public Item toDomain(ItemEntity entity, Object personaOwner, Object codigoOwner) {
        if (entity == null) {
            return null;
        }
        Item.ItemBuilder builder = Item.builder()
                .itemId(entity.getItemId())
                .legajoId(entity.getLegajoId())
                .anho(entity.getAnho())
                .mes(entity.getMes())
                .codigoId(entity.getCodigoId())
                .persona(toPersona(personaOwner))
                .codigo(toCodigo(codigoOwner));
        if (entity.getCodigoNombre() != null) {
            builder.codigoNombre(entity.getCodigoNombre());
        }
        if (entity.getImporte() != null) {
            builder.importe(entity.getImporte());
        }
        return builder.build();
    }

    private PersonaItem toPersona(Object persona) {
        if (persona == null) {
            return null;
        }
        var p = (um.haberes.core.hexagonal.personas.persona.domain.model.Persona) persona;
        var d = p.getDependencia();
        DependenciaItem dependencia = null;
        if (d != null) {
            var f = d.getFacultad();
            var g = d.getGeografica();
            dependencia = DependenciaItem.builder()
                    .dependenciaId(d.getDependenciaId()).nombre(d.getNombre()).acronimo(d.getAcronimo())
                    .facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                    .facultad(f == null ? null : FacultadItemResumen.builder()
                            .facultadId(f.getFacultadId()).nombre(f.getNombre()).reducido(f.getReducido())
                            .server(f.getServer()).backendServer(f.getBackendServer())
                            .backendPort(f.getBackendPort()).dbName(f.getDbName()).dsn(f.getDsn()).build())
                    .geografica(g == null ? null : GeograficaItemResumen.builder()
                            .geograficaId(g.getGeograficaId()).nombre(g.getNombre()).reducido(g.getReducido())
                            .desarraigo(g.getDesarraigo()).geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build())
                    .build();
        }
        return PersonaItem.builder()
                .legajoId(p.getLegajoId()).documento(p.getDocumento())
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

    private CodigoItem toCodigo(Object codigo) {
        if (codigo == null) {
            return null;
        }
        var c = (um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo) codigo;
        var a1 = c.getAfipConceptoSueldoPrimerSemestre();
        var a2 = c.getAfipConceptoSueldoSegundoSemestre();
        return CodigoItem.builder()
                .codigoId(c.getCodigoId()).nombre(c.getNombre()).docente(c.getDocente())
                .noDocente(c.getNoDocente()).transferible(c.getTransferible())
                .afipConceptoSueldoIdPrimerSemestre(c.getAfipConceptoSueldoIdPrimerSemestre())
                .afipConceptoSueldoIdSegundoSemestre(c.getAfipConceptoSueldoIdSegundoSemestre())
                .afipConceptoSueldoPrimerSemestre(a1 == null ? null : AfipConceptoItem.builder()
                        .afipConceptoSueldoId(a1.getAfipConceptoSueldoId())
                        .descripcion(a1.getDescripcion()).asignado(a1.getAsignado()).build())
                .afipConceptoSueldoSegundoSemestre(a2 == null ? null : AfipConceptoItem.builder()
                        .afipConceptoSueldoId(a2.getAfipConceptoSueldoId())
                        .descripcion(a2.getDescripcion()).asignado(a2.getAsignado()).build())
                .build();
    }
}
