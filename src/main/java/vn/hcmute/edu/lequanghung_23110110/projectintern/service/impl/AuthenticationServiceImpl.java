package vn.hcmute.edu.lequanghung_23110110.projectintern.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import vn.hcmute.edu.lequanghung_23110110.projectintern.common.RoleCode;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.TokenType;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.UserProvider;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.UserStatus;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.response.TokenResponse;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.SignInRequest;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.GoogleLoginRequest;
import vn.hcmute.edu.lequanghung_23110110.projectintern.model.UsersEntity;
import vn.hcmute.edu.lequanghung_23110110.projectintern.model.RolesEntity;
import vn.hcmute.edu.lequanghung_23110110.projectintern.repository.UserRepository;
import vn.hcmute.edu.lequanghung_23110110.projectintern.repository.RoleRepository;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.AuthenticationService;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.JwtService;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "AUTHENTICATION-SERVICE")
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Value("${spring.security.oauth2.client.registration.google.client-id:1003440788648-93a0vud021u18ocokchv297v5ck11bvt.apps.googleusercontent.com}")
    private String googleClientId;

    @Override
    public TokenResponse getAccessToken(SignInRequest req) throws AccessDeniedException {
        log.info("Get access token");

        List<String> authorities = new ArrayList<>();
        UsersEntity user = userRepository.findByEmail(req.getEmail());
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Sai email hoặc mật khẩu");
        }

        try {
            Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));

            log.info("isAuthenticated = {}", authenticate.isAuthenticated());
            log.info("Authorities: {}", authenticate.getAuthorities());
            authenticate.getAuthorities().forEach(authority -> authorities.add(authority.getAuthority()));

            SecurityContextHolder.getContext().setAuthentication(authenticate);
        } catch (BadCredentialsException e) {
            log.error("Login fail, message= {}", e.getMessage());
            throw e;
        } catch (DisabledException e) {
            log.error("Login fail, message= {}", e.getMessage());
            throw new AccessDeniedException(e.getMessage());
        }

        String accessToken = jwtService.generateAccessToken(req.getEmail(), authorities);
        String refreshToken = jwtService.generateRefreshToken(req.getEmail(), authorities);

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public TokenResponse getRefreshToken(String req) throws AccessDeniedException {
        log.info("Refresh access token");

        try {
            // Extract email from refresh token
            String email = jwtService.extractEmail(req, TokenType.REFRESH_TOKEN);

            // Get user information
            var user = userRepository.findByEmail(email);
            if (user == null) {
                throw new AccessDeniedException("User not found from refresh token");
            }
            List<String> authorities = new ArrayList<>();
            RoleCode roleCode = user.getRole() != null ? user.getRole().getCode() : RoleCode.CUSTOMER;
            authorities.add("ROLE_" + roleCode.name());

            // Generate new access token
            String newAccessToken = jwtService.generateAccessToken(email, authorities);

            return TokenResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(req)
                    .build();
        } catch (AccessDeniedException e) {
            log.error("Refresh token fail, message= {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public TokenResponse verifyGoogleToken(GoogleLoginRequest req) throws Exception {
        log.info("Verify Google ID token");

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                .setAudience(Collections.singletonList(googleClientId))
                .build();

        GoogleIdToken idToken = verifier.verify(req.getIdToken());
        if (idToken != null) {
            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            if (email == null || email.isBlank()) {
                throw new AccessDeniedException("Google account does not provide a valid email");
            }
            String name = (String) payload.get("name");
            String pictureUrl = (String) payload.get("picture");
            String providerId = payload.getSubject();

            UsersEntity user = userRepository.findByEmail(email);

            if (user == null) {
                // Đăng ký user tự động với mật khẩu trống
                user = new UsersEntity();
                user.setEmail(email);
                user.setFullName(name);
                user.setAvatarUrl(pictureUrl);
                user.setProvider(UserProvider.GOOGLE.name());
                user.setProviderId(providerId);
                user.setEmailVerified(true); // Google email always verified
                user.setStatus(UserStatus.ACTIVE);

                RolesEntity role = roleRepository.findByCode(RoleCode.CUSTOMER);
                if (role == null) {
                    throw new AccessDeniedException("Default role CUS not found");
                }
                user.setRole(role);

                userRepository.save(user);
            } else {
                // Update missing Google info if they signed up locally but now login with Google
                boolean isUpdated = false;
                if(user.getProviderId() == null) {
                    user.setProviderId(providerId);
                    user.setProvider(UserProvider.GOOGLE.name());
                    isUpdated = true;
                }
                if(user.getAvatarUrl() == null && pictureUrl != null) {
                    user.setAvatarUrl(pictureUrl);
                    isUpdated = true;
                }
                if(!user.getEmailVerified()){
                    user.setEmailVerified(true);
                    isUpdated = true;
                }
                if (isUpdated) userRepository.save(user);
            }

            // Create Authorities list
            List<String> authorities = new ArrayList<>();
            RoleCode roleCode = user.getRole() != null ? user.getRole().getCode() : RoleCode.CUSTOMER;
            authorities.add("ROLE_" + roleCode.name());

            // Generate Tokens
            String accessToken = jwtService.generateAccessToken(email, authorities);
            String refreshToken = jwtService.generateRefreshToken(email, authorities);

            return TokenResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .build();
        } else {
            throw new AccessDeniedException("Invalid Google ID token");
        }
    }
}
