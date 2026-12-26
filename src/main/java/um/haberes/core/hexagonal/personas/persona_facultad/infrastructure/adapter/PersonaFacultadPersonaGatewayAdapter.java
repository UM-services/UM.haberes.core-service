package um.haberes.core.hexagonal.personas.persona_facultad.infrastructure.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.DependenciaResumen;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.FacultadResumen;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.PersonaResumen;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.ports.out.PersonaFacultadPersonaGateway;

@Component
@RequiredArgsConstructor
public class PersonaFacultadPersonaGatewayAdapter implements PersonaFacultadPersonaGateway {

    private final GetPersonaByLegajoUseCase getPersonaByLegajoUseCase;

    @Override
    public Optional<PersonaResumen> porLegajo(Long legajoId) {
        return getPersonaByLegajoUseCase.getPersonaByLegajo(legajoId).map(p -> {
            var d = p.getDependencia();
            DependenciaResumen dependencia = null;
            if (d != null) {
                var df = d.getFacultad();
                var dg = d.getGeografica();
                dependencia = DependenciaResumen.builder()
                        .dependenciaId(d.getDependenciaId())
                        .nombre(d.getNombre())
                        .acronimo(d.getAcronimo())
                        .facultadId(d.getFacultadId())
                        .geograficaId(d.getGeograficaId())
                        .facultad(df == null ? null : FacultadResumen.builder()
                                .facultadId(df.getFacultadId()).nombre(df.getNombre())
                                .reducido(df.getReducido()).server(df.getServer())
                                .backendServer(df.getBackendServer()).backendPort(df.getBackendPort())
                                .dbName(df.getDbName()).dsn(df.getDsn()).build())
                        .geografica(dg == null ? null : GeograficaResumen.builder()
                                .geograficaId(dg.getGeograficaId()).nombre(dg.getNombre())
                                .reducido(dg.getReducido()).desarraigo(dg.getDesarraigo())
                                .geograficaIdReemplazo(dg.getGeograficaIdReemplazo()).build())
                        .build();
            }
            return PersonaResumen.builder()
                    .legajoId(p.getLegajoId()).documento(p.getDocumento())
                    .apellido(p.getApellido()).nombre(p.getNombre())
                    .nacimiento(p.getNacimiento()).altaDocente(p.getAltaDocente())
                    .ajusteDocente(p.getAjusteDocente()).altaAdministrativa(p.getAltaAdministrativa())
                    .ajusteAdministrativo(p.getAjusteAdministrativo()).altaEtec(p.getAltaEtec())
                    .estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                    .reemplazoDesarraigo(p.getReemplazoDesarraigo())
                    .mitadDesarraigo(p.getMitadDesarraigo()).cuil(p.getCuil())
                    .posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida())
                    .estadoAfip(p.getEstadoAfip()).dependenciaId(p.getDependenciaId())
                    .dependencia(dependencia).salida(p.getSalida()).obraSocial(p.getObraSocial())
                    .actividadAfip(p.getActividadAfip()).localidadAfip(p.getLocalidadAfip())
                    .situacionAfip(p.getSituacionAfip())
                    .modeloContratacionAfip(p.getModeloContratacionAfip()).build();
        });
    }
}
