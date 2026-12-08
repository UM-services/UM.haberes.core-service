package um.haberes.core.hexagonal.configuracion.empresa.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Empleador que emite el recibo y el archivo LSD. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Empresa {

    private Long empresaId;

    @Builder.Default
    private String razonSocial = "";

    @Builder.Default
    private String cuit = "";

    @Builder.Default
    private String domicilio = "";

    @Builder.Default
    private String localidad = "";

    @Builder.Default
    private String logoPath = "";

    @Builder.Default
    private String certificadoPath = "";

    @Builder.Default
    private Byte activo = 1;

    private LocalDateTime created;

    private LocalDateTime updated;
}
