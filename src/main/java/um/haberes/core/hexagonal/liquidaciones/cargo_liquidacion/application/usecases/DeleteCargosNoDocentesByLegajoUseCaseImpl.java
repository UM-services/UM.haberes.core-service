package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.usecases;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.audit.AuditBulkScope;
import um.haberes.core.audit.AuditBulkService;
import um.haberes.core.audit.BulkContext;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.DeleteCargosNoDocentesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CategoriaGeneracionGateway;

@Component
@RequiredArgsConstructor
public class DeleteCargosNoDocentesByLegajoUseCaseImpl implements DeleteCargosNoDocentesByLegajoUseCase {

    private static final String SITUACION_ACTIVA = "A";

    private final CargoLiquidacionRepository cargoLiquidacionRepository;
    private final CategoriaGeneracionGateway categoriaGateway;
    private final AuditBulkService auditBulk;

    @Transactional
    @Override
    public void deleteCargosNoDocentesByLegajo(Long legajoId, Integer anho, Integer mes) {
        List<Integer> categoriaIds = categoriaGateway.noDocentes().stream()
                .map(CategoriaLiquidacion::getCategoriaId)
                .collect(Collectors.toList());
        try (AuditBulkScope ignored = auditBulk.begin(
                BulkContext.of("borrado-cargos-no-docentes", anho, mes, legajoId))) {
            cargoLiquidacionRepository.deleteAllByLegajoIdAndAnhoAndMesAndSituacionAndCategoriaIdIn(legajoId, anho,
                    mes, SITUACION_ACTIVA, categoriaIds);
        }
    }
}
