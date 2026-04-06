package vn.hcmute.edu.lequanghung_23110110.projectintern.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.EmailService;

@RestController
@RequiredArgsConstructor
@Slf4j(topic = "EMAIL-CONTROLLER")
public class EmailController {
    private final EmailService emailService;

    @GetMapping("/verify-email")
    public void emailVerification(@RequestParam String to, String name) {
        log.info("Verifying email to {}", to);
        emailService.emailVerification(to, name);
    }
}
