package vn.hcmute.edu.lequanghung_23110110.projectintern.service.impl;

import brevo.ApiClient;
import brevo.ApiException;
import brevo.Configuration;
import brevoApi.TransactionalEmailsApi;
import brevoModel.CreateSmtpEmail;
import brevoModel.SendSmtpEmail;
import brevoModel.SendSmtpEmailTo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.hcmute.edu.lequanghung_23110110.projectintern.config.BrevoProperties;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.EmailService;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class BrevoEmailServiceImpl implements EmailService {

    private final BrevoProperties brevoProperties;

    @Override
    public void emailVerification(String to, String name) {
        String secretCode = java.util.UUID.randomUUID().toString();
        emailVerification(to, name, secretCode);
    }

    @Override
    public void emailVerification(String to, String name, String secretCode) {
        log.info("Send email verification to {}", to);

        ApiClient apiClient = Configuration.getDefaultApiClient();
        apiClient.setApiKey(Objects.requireNonNull(brevoProperties.getApiKey(),"Brevo API key is required"));

        TransactionalEmailsApi transactionalEmailsApi = new TransactionalEmailsApi(apiClient);

        // 2. Cấu hình người nhận
        SendSmtpEmailTo recipient = new SendSmtpEmailTo().email(to).name(name);
        String verificationToken = String.format("?secretCode=%s", secretCode);

        java.util.Map<String, Object> params = new java.util.HashMap<>();
        String verifyLink = Objects.requireNonNull(brevoProperties.getVerificationLink()) + verificationToken;
        params.put("VERIFY_LINK", verifyLink); // Khớp với {{ params.VERIFY_LINK }}
        params.put("VERIFY_URL", verifyLink);  // Backward-compatible nếu template cũ dùng VERIFY_URL
        params.put("FULL_NAME", name);

        SendSmtpEmail sendSmtpEmail = new SendSmtpEmail()
                .to(List.of(recipient))
                .templateId(Objects.requireNonNull(brevoProperties.getTemplateIdEmailVerification(), "Brevo verification template ID is required"))
                .params(params);


        try {
            CreateSmtpEmail response = transactionalEmailsApi.sendTransacEmail(sendSmtpEmail);
            log.info("Verification email sent successfully. messageId={}", response.getMessageId());
        } catch (ApiException exception) {
            log.error("Failed to send verification email via Brevo. status={}, body={}",
                    exception.getCode(), exception.getResponseBody(), exception);
            throw new RuntimeException("Failed to send verification email via Brevo", exception);
        }

    }
}
