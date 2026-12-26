package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.usecases;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.audit.AuditBulkScope;
import um.haberes.core.audit.AuditBulkService;
import um.haberes.core.audit.BulkContext;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.DeleteCargosDocentesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CategoriaGeneracionGateway;

@Component
@RequiredArgsConstructor
public class DeleteCargosDocentesByLegajoUseCaseImpl implements DeleteCargosDocentesByLegajoUseCase {

    private static final String SITUACION_ACTIVA = "A";

    private final CargoLiquidacionRepository cargoLiquidacionRepository;
    private final CategoriaGeneracionGateway categoriaGateway;
    private final AuditBulkService auditBulk;

    @Transactional
    @Override
    public void deleteCargosDocentesByLegajo(Long legajoId, Integer anho, Integer mes) {
        List<Integer> categoriaIds = categoriaGateway.docentes().stream()
                .filter(categoria -> categoria.getPuntos() == null
                        || categoria.getPuntos().compareTo(BigDecimal.ZERO) == 0)
                .map(CategoriaLiquidacion::getCategoriaId)
                .collect(Collectors.toList());
        try (AuditBulkScope ignored = auditBulk.begin(
                BulkContext.of("borrado-cargos-docentes", anho, mes, legajoId))) {
            cargoLiquidacionRepository.deleteAllByLegajoIdAndAnhoAndMesAndSituacionAndCategoriaIdIn(legajoId, anho,
                    mes, SITUACION_ACTIVA, categoriaIds);
        }
    }
}
