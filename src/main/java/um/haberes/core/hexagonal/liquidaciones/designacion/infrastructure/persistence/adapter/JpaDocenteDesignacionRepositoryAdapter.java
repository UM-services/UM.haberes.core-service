package um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.model.DocenteDesignacion;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.out.DocenteDesignacionRepository;
import um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.entity.DocenteDesignacionEntity;
import um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.repository.JpaDocenteDesignacionRepository;

@Component
@RequiredArgsConstructor
public class JpaDocenteDesignacionRepositoryAdapter implements DocenteDesignacionRepository {
    private final JpaDocenteDesignacionRepository repository;
    @Override public List<DocenteDesignacion> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream().map(this::toDomain).toList();
    }
    @Override public List<DocenteDesignacion> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return repository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes).stream().map(this::toDomain).toList();
    }

    private DocenteDesignacion toDomain(DocenteDesignacionEntity e) {
        if (e == null) return null;
        return DocenteDesignacion.builder()
                .legajoId(e.getLegajoId())
                .anho(e.getAnho())
                .mes(e.getMes())
                .facultadId(e.getFacultadId())
                .geograficaId(e.getGeograficaId())
                .espacio(e.getEspacio())
                .horasSemanales(e.getHorasSemanales())
                .cargo(e.getCargo())
                .designacion(e.getDesignacion())
                .horasDesignacion(e.getHorasDesignacion())
                .anual(e.getAnual())
                .semestre1(e.getSemestre1())
                .semestre2(e.getSemestre2())
                .build();
    }
}
