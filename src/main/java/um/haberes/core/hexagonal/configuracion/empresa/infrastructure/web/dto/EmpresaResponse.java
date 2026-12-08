package um.haberes.core.hexagonal.configuracion.empresa.infrastructure.web.dto;

import java.time.LocalDateTime;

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
public class EmpresaResponse {

    private Long empresaId;
    private String razonSocial;
    private String cuit;
    private String domicilio;
    private String localidad;
    private String logoPath;
    private String certificadoPath;
    private Byte activo;
    private LocalDateTime created;
    private LocalDateTime updated;
}
