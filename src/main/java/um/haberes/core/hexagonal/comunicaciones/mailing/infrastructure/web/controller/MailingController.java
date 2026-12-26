package um.haberes.core.hexagonal.comunicaciones.mailing.infrastructure.web.controller;

import java.util.List;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.comunicaciones.mailing.application.service.MailingService;
import um.haberes.core.util.transfer.MailInfo;

@RestController
@RequestMapping("/api/haberes/core/mailing")
@RequiredArgsConstructor
public class MailingController {
    private final MailingService service;

    @PostMapping("/")
    public ResponseEntity<Void> mailing(@RequestBody List<MailInfo> mails) throws MessagingException {
        service.mailing(mails);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
