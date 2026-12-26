package um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.PersonaAntiguedad;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadPersonaGateway;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaSnapshotByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class AntiguedadPersonaGatewayAdapter implements AntiguedadPersonaGateway {
    private final GetPersonaSnapshotByLegajoUseCase personaUseCase;

    @Override
    public Optional<PersonaAntiguedad> findByLegajoId(Long legajoId) {
        return personaUseCase.findByLegajoId(legajoId).map(p -> PersonaAntiguedad.builder()
                .legajoId(p.getLegajoId()).documento(p.getDocumento()).apellido(p.getApellido()).nombre(p.getNombre())
                .nacimiento(p.getNacimiento()).altaDocente(p.getAltaDocente()).ajusteDocente(p.getAjusteDocente())
                .altaAdministrativa(p.getAltaAdministrativa()).ajusteAdministrativo(p.getAjusteAdministrativo())
                .altaEtec(p.getAltaEtec()).estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo()).mitadDesarraigo(p.getMitadDesarraigo()).cuil(p.getCuil())
                .posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida()).estadoAfip(p.getEstadoAfip())
                .dependenciaId(p.getDependenciaId()).salida(p.getSalida()).obraSocial(p.getObraSocial())
                .actividadAfip(p.getActividadAfip()).localidadAfip(p.getLocalidadAfip()).situacionAfip(p.getSituacionAfip())
                .modeloContratacionAfip(p.getModeloContratacionAfip()).created(p.getCreated()).updated(p.getUpdated())
                .build());
    }

    @Override
    public List<PersonaAntiguedad> findByLegajoIds(List<Long> legajoIds) {
        return personaUseCase.findByLegajoIds(legajoIds).stream().map(p -> PersonaAntiguedad.builder()
                .legajoId(p.getLegajoId()).documento(p.getDocumento()).apellido(p.getApellido()).nombre(p.getNombre())
                .nacimiento(p.getNacimiento()).altaDocente(p.getAltaDocente()).ajusteDocente(p.getAjusteDocente())
                .altaAdministrativa(p.getAltaAdministrativa()).ajusteAdministrativo(p.getAjusteAdministrativo())
                .altaEtec(p.getAltaEtec()).estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo()).mitadDesarraigo(p.getMitadDesarraigo()).cuil(p.getCuil())
                .posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida()).estadoAfip(p.getEstadoAfip())
                .dependenciaId(p.getDependenciaId()).salida(p.getSalida()).obraSocial(p.getObraSocial())
                .actividadAfip(p.getActividadAfip()).localidadAfip(p.getLocalidadAfip()).situacionAfip(p.getSituacionAfip())
                .modeloContratacionAfip(p.getModeloContratacionAfip()).created(p.getCreated()).updated(p.getUpdated())
                .build()).toList();
    }
}
