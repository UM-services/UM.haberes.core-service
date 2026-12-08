package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ControlContribucionLoteRequest {

    @NotNull
    @Size(max = 200)
    private List<@Valid ControlContribucionRequest> filas = new ArrayList<>();
}
