package um.haberes.core.hexagonal.personas.persona.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.ValidateMailUseCase;

@RestController
@RequestMapping("/api/haberes/core/tool")
@Slf4j
@RequiredArgsConstructor
public class ToolController {
    private final ValidateMailUseCase validateMailUseCase;

    @PostMapping("/mailvalidate")
    public ResponseEntity<Boolean> mailvalidate(@RequestBody List<String> mails) {
        log.debug(mails.toString());
        return new ResponseEntity<>(validateMailUseCase.mailvalidate(mails.get(0)), HttpStatus.OK);
    }
}
