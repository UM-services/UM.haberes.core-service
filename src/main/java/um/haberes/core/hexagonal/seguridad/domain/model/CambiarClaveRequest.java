package um.haberes.core.hexagonal.seguridad.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@ToString(exclude = { "currentPassword", "newPassword", "reClaveNueva" })
public class CambiarClaveRequest {
    private Long legajoId;
    private String currentPassword;
    private String newPassword;
    private String reClaveNueva;
}
