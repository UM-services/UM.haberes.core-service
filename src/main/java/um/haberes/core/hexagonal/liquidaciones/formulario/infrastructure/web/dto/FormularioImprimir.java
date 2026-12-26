package um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.web.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class FormularioImprimir {
    private List<?> legajoControls = null;
    private List<?> contactos = null;
}
