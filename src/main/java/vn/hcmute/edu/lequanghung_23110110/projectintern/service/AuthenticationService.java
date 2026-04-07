package vn.hcmute.edu.lequanghung_23110110.projectintern.service;

import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.SignInRequest;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.GoogleLoginRequest;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.response.TokenResponse;
import org.springframework.security.access.AccessDeniedException;

public interface AuthenticationService {
    TokenResponse getAccessToken(SignInRequest req) throws AccessDeniedException;

    TokenResponse getRefreshToken(String req) throws AccessDeniedException;

    TokenResponse verifyGoogleToken(GoogleLoginRequest req) throws Exception;
}
