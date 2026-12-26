package um.haberes.core.hexagonal.etec.presentismo_horas.application.service;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.presentismo_horas.application.exception.EtecPresentismoHorasConflictoException;
import um.haberes.core.hexagonal.etec.presentismo_horas.application.exception.EtecPresentismoHorasException;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.model.EtecPresentismoHoras;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.out.EtecHorasPresentismoGateway;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.out.EtecPeriodoAcreditacionGateway;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.out.EtecPresentismoHorasRepository;

/**
 * Reglas de la pérdida de presentismo ETEC por horas: período abierto, motivo obligatorio,
 * cursos ETEC con horas en el período y una sola pérdida por legajo/período.
 */
@Component
@RequiredArgsConstructor
public class EtecPresentismoHorasValidator {

    private final EtecPresentismoHorasRepository repository;

    private final EtecHorasPresentismoGateway horasGateway;

    private final EtecPeriodoAcreditacionGateway acreditacionGateway;

    public void validarAlta(EtecPresentismoHoras presentismo) {
        if (presentismo.getLegajoId() == null) {
            throw new EtecPresentismoHorasException("El legajo es obligatorio");
        }
        validarMotivo(presentismo.getMotivo());
        validarPeriodo(presentismo.getAnho(), presentismo.getMes());
        validarPeriodoAbierto(presentismo.getAnho(), presentismo.getMes());
        if (!tieneCargosHoras(presentismo.getLegajoId(), presentismo.getAnho(), presentismo.getMes())) {
            throw new EtecPresentismoHorasException(
                    "El legajo no tiene cargos ETEC por horas con horas en el período "
                            + presentismo.getMes() + "/" + presentismo.getAnho());
        }
        if (repository.existsByLegajoIdAndPeriodo(
                presentismo.getLegajoId(), presentismo.getAnho(), presentismo.getMes())) {
            throw new EtecPresentismoHorasConflictoException(
                    "El legajo ya tiene registrada la pérdida de presentismo por horas para ese período");
        }
    }

    public void validarMotivo(String motivo) {
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new EtecPresentismoHorasException(
                    "El motivo es obligatorio para registrar la pérdida de presentismo por horas");
        }
        if (motivo.trim().length() > 255) {
            throw new EtecPresentismoHorasException("El motivo no puede superar los 255 caracteres");
        }
    }

    public void validarPeriodo(Integer anho, Integer mes) {
        if (anho == null || mes == null || anho < 2000 || anho > 2100 || mes < 1 || mes > 12) {
            throw new EtecPresentismoHorasException("El período informado no es válido");
        }
    }

    public void validarPeriodoAbierto(Integer anho, Integer mes) {
        if (acreditacionGateway.estaAcreditado(anho, mes)) {
            throw new EtecPresentismoHorasConflictoException(
                    "El período " + mes + "/" + anho
                            + " está acreditado: no se puede modificar el presentismo");
        }
    }

    /**
     * Reutiliza la regla de horas ETEC: el legajo tiene cargos por horas si sus cursos de la
     * facultad 15 suman horas semanales mayores a cero en alguna sede.
     */
    public boolean tieneCargosHoras(Long legajoId, Integer anho, Integer mes) {
        if (legajoId == null) {
            return false;
        }
        try {
            Map<Integer, BigDecimal> sedes = horasGateway.horasPorSede(legajoId, anho, mes);
            return sedes.values().stream()
                    .anyMatch(horas -> horas != null && horas.compareTo(BigDecimal.ZERO) > 0);
        } catch (RuntimeException e) {
            throw new EtecPresentismoHorasException(
                    "No se pudieron leer las horas ETEC del legajo: " + e.getMessage());
        }
    }
}
