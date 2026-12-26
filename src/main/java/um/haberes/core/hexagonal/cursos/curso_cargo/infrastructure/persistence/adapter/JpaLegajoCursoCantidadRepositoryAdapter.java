package um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.LegajoCursoCantidad;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.out.LegajoCursoCantidadRepository;
import um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.entity.LegajoCursoCantidadEntity;
import um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.repository.JpaLegajoCursoCantidadRepository;

@Component
@RequiredArgsConstructor
public class JpaLegajoCursoCantidadRepositoryAdapter implements LegajoCursoCantidadRepository {
    private final JpaLegajoCursoCantidadRepository repository;
    @Override public List<LegajoCursoCantidad> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream().map(this::toDomain).toList();
    }

    private LegajoCursoCantidad toDomain(LegajoCursoCantidadEntity e) {
        if (e == null) return null;
        return LegajoCursoCantidad.builder()
                .uniqueId(e.getUniqueId())
                .anho(e.getAnho())
                .mes(e.getMes())
                .legajoId(e.getLegajoId())
                .facultadId(e.getFacultadId())
                .geograficaId(e.getGeograficaId())
                .anuales(e.getAnuales())
                .semestre1(e.getSemestre1())
                .semestre2(e.getSemestre2())
                .build();
    }
}
