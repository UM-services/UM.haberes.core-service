package um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.dto;

public record ReciboLoteItemResponse(Long legajoId, Long reciboId, String estado, String error) {
}
