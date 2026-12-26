package um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.model.PersonaSearch;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.PersonaSearchRepository;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaSearchEntity;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.repository.JpaPersonaSearchRepository;

@Component
@RequiredArgsConstructor
public class PersonaSearchRepositoryAdapter implements PersonaSearchRepository {
    private final JpaPersonaSearchRepository repository;

    @Override
    public List<PersonaSearch> findMatching(List<String> conditions) {
        return repository.findAllByStrings(conditions).stream().map(this::toDomain).toList();
    }

    private PersonaSearch toDomain(PersonaSearchEntity e) {
        if (e == null) return null;
        return PersonaSearch.builder()
                .legajoId(e.getLegajoId()).documento(e.getDocumento()).apellido(e.getApellido())
                .nombre(e.getNombre()).nacimiento(e.getNacimiento()).altaDocente(e.getAltaDocente())
                .ajusteDocente(e.getAjusteDocente()).altaAdministrativa(e.getAltaAdministrativa())
                .ajusteAdministrativo(e.getAjusteAdministrativo()).altaEtec(e.getAltaEtec())
                .estadoCivil(e.getEstadoCivil()).situacionId(e.getSituacionId())
                .reemplazoDesarraigo(e.getReemplazoDesarraigo()).mitadDesarraigo(e.getMitadDesarraigo())
                .cuil(e.getCuil()).posgrado(e.getPosgrado()).estado(e.getEstado()).liquida(e.getLiquida())
                .estadoAfip(e.getEstadoAfip()).dependenciaId(e.getDependenciaId()).salida(e.getSalida())
                .obraSocial(e.getObraSocial()).actividadAfip(e.getActividadAfip())
                .localidadAfip(e.getLocalidadAfip()).situacionAfip(e.getSituacionAfip())
                .modeloContratacionAfip(e.getModeloContratacionAfip()).search(e.getSearch()).build();
    }
}
