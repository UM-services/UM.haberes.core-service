package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto;

public record ReciboVerificacionPublicaResponse(String numero, Integer anho, Integer mes,
                                                 String tipo, String estado, String hashContenido) {
}
