package um.haberes.core.hexagonal.liquidaciones.item.infrastructure.web.mapper;

import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.web.dto.PersonaResponse;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.web.dto.DependenciaResponse;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.web.dto.FacultadDependenciaResponse;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.web.dto.GeograficaDependenciaResponse;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.item.domain.model.AfipConceptoItem;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.CodigoItem;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.web.dto.AfipConceptoSueldoItemResponse;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.web.dto.CodigoItemResponse;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.web.dto.ItemRequest;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.web.dto.ItemResponse;

@Component
public class ItemDtoMapper {

    public Item toDomain(ItemRequest request) {
        if (request == null) {
            return null;
        }
        Item.ItemBuilder builder = Item.builder()
                .legajoId(request.getLegajoId())
                .anho(request.getAnho())
                .mes(request.getMes())
                .codigoId(request.getCodigoId())
                .importe(request.getImporte());
        if (request.getCodigoNombre() != null) {
            builder.codigoNombre(request.getCodigoNombre());
        }
        return builder.build();
    }

    public ItemResponse toResponse(Item domain) {
        if (domain == null) {
            return null;
        }
        return ItemResponse.builder()
                .itemId(domain.getItemId())
                .legajoId(domain.getLegajoId())
                .anho(domain.getAnho())
                .mes(domain.getMes())
                .codigoId(domain.getCodigoId())
                .codigoNombre(domain.getCodigoNombre())
                .importe(domain.getImporte())
                .codigo(toCodigoResponse(domain.getCodigo()))
                .persona(toPersonaResponse(domain))
                .build();
    }

    private PersonaResponse toPersonaResponse(Item domain) {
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

    private CodigoItemResponse toCodigoResponse(CodigoItem c) {
        if (c == null) {
            return null;
        }
        return CodigoItemResponse.builder()
                .codigoId(c.getCodigoId()).nombre(c.getNombre()).docente(c.getDocente())
                .noDocente(c.getNoDocente()).transferible(c.getTransferible())
                .afipConceptoSueldoIdPrimerSemestre(c.getAfipConceptoSueldoIdPrimerSemestre())
                .afipConceptoSueldoIdSegundoSemestre(c.getAfipConceptoSueldoIdSegundoSemestre())
                .afipConceptoSueldoPrimerSemestre(toAfip(c.getAfipConceptoSueldoPrimerSemestre()))
                .afipConceptoSueldoSegundoSemestre(toAfip(c.getAfipConceptoSueldoSegundoSemestre()))
                .build();
    }

    private AfipConceptoSueldoItemResponse toAfip(AfipConceptoItem a) {
        if (a == null) {
            return null;
        }
        return AfipConceptoSueldoItemResponse.builder()
                .afipConceptoSueldoId(a.getAfipConceptoSueldoId()).descripcion(a.getDescripcion())
                .asignado(a.getAsignado()).build();
    }
}
