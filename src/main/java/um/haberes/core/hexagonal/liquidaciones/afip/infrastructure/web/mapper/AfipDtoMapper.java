package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.web.mapper;

import java.util.Base64;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ArchivoAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.LegajoOmitidoAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.web.dto.AfipResponse;
import um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.web.dto.LegajoOmitidoResponse;

@Component
public class AfipDtoMapper {

    public AfipResponse toResponse(ArchivoAfip archivo) {
        return AfipResponse.builder()
                .nombreArchivo(archivo.getNombreArchivo())
                .variante(archivo.getVariante() == null ? null : archivo.getVariante().name())
                .contenido(Base64.getEncoder().encodeToString(archivo.getContenido()))
                .cantidadRegistros(archivo.getCantidad())
                .omitidos(archivo.getOmitidos().stream().map(this::toResponse).toList())
                .advertencias(archivo.getAdvertencias())
                .build();
    }

    private LegajoOmitidoResponse toResponse(LegajoOmitidoAfip omitido) {
        return LegajoOmitidoResponse.builder()
                .legajoId(omitido.getLegajoId())
                .apellidoNombre(omitido.getApellidoNombre())
                .motivo(omitido.getMotivo())
                .build();
    }
}
