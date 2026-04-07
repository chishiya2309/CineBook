package vn.hcmute.edu.lequanghung_23110110.projectintern.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.SignInRequest;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.GoogleLoginRequest;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.response.TokenResponse;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.AuthenticationService;
import jakarta.validation.Valid;

import org.springframework.security.access.AccessDeniedException;

@RestController
@RequestMapping("/auth")
@Slf4j(topic = "AUTHENTICATION-CONTROLLER")
@Tag(name = "Authentication Controller")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @Operation(summary = "Access token", description = "Get access token and refresh token by email and password")
    @PostMapping("/access-token")
    public TokenResponse getAccessToken(@Valid @RequestBody SignInRequest req) throws AccessDeniedException {
        log.info("Access token request");
        return authenticationService.getAccessToken(req);
    }

    @Operation(summary = "Login", description = "Đăng nhập bằng email/password và trả về access token + refresh token")
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody SignInRequest req) throws AccessDeniedException {
        log.info("Login request");
        return authenticationService.getAccessToken(req);
    }

    @Operation(summary = "Google Login", description = "Verify Google ID token and return access/refresh token")
    @PostMapping("/google")
    public TokenResponse verifyGoogleToken(@Valid @RequestBody GoogleLoginRequest req) throws Exception {
        log.info("Google login request");
        return authenticationService.verifyGoogleToken(req);
    }

    @Operation(summary = "Refresh token", description = "Get new access token by refresh token")
    @PostMapping("/refresh-token")
    public TokenResponse getRefreshToken(@RequestBody String refreshToken) throws AccessDeniedException {
        log.info("Refresh token request");

        return authenticationService.getRefreshToken(refreshToken);
    }
}
