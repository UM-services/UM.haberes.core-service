package um.haberes.core.hexagonal.configuracion.build.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Build {
    private Long build;
    private LocalDateTime created;
    private LocalDateTime updated;
}
