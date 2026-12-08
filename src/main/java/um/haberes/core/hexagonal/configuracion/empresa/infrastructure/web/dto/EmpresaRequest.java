package um.haberes.core.hexagonal.configuracion.empresa.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
public class EmpresaRequest {

    @NotBlank
    @Size(max = 200)
    private String razonSocial;

    @NotBlank
    @Pattern(regexp = "\\d{11}", message = "El CUIT debe tener 11 dígitos")
    private String cuit;

    @NotBlank
    @Size(max = 200)
    private String domicilio;

    @Size(max = 100)
    private String localidad;

    @Size(max = 255)
    private String logoPath;

    @Size(max = 255)
    private String certificadoPath;

    private Byte activo;
}
