package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.web.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AfipResponse {

    private String nombreArchivo;

    private String variante;

    /** Contenido del archivo en Base64 (windows-1252, CRLF). */
    private String contenido;

    private Integer cantidadRegistros;

    @Builder.Default
    private List<LegajoOmitidoResponse> omitidos = new ArrayList<>();

    @Builder.Default
    private List<String> advertencias = new ArrayList<>();
}
