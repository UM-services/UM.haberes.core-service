package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

public record InicioAsientoSueldosJobResponse(boolean iniciado, String motivo, AsientoSueldosJobResponse job) {
}
