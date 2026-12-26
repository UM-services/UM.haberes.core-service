package um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.model.Designacion;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.out.DesignacionRepository;
import um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.entity.DesignacionEntity;
import um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.repository.JpaDesignacionRepository;

@Component
@RequiredArgsConstructor
public class JpaDesignacionRepositoryAdapter implements DesignacionRepository {
    private final JpaDesignacionRepository repository;

    @Override
    public List<Designacion> findAllByCategoriaIdNotNull() {
        return repository.findAllByCategoriaIdNotNull().stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Designacion> findByDesignacionTipoIdAndCargoTipoIdAndAnualAndSemestral(
            Integer designacionTipoId, Integer cargoTipoId, Byte anual, Byte semestral) {
        return repository.findByDesignacionTipoIdAndCargoTipoIdAndAnualAndSemestral(
                designacionTipoId, cargoTipoId, anual, semestral).map(this::toDomain);
    }

    private Designacion toDomain(DesignacionEntity e) {
        if (e == null) return null;
        return Designacion.builder().categoriaId(e.getCategoriaId()).designacionTipoId(e.getDesignacionTipoId())
                .cargoTipoId(e.getCargoTipoId()).anual(e.getAnual()).semestral(e.getSemestral())
                .aCargo(e.getACargo()).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
