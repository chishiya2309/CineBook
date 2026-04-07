package vn.hcmute.edu.lequanghung_23110110.projectintern.service;

import vn.hcmute.edu.lequanghung_23110110.projectintern.common.TokenType;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

public interface JwtService {
    String generateAccessToken(String email, List<String> authorities);
    String generateRefreshToken(String email, List<String> authorities);
    String extractEmail(String token, TokenType type) throws AccessDeniedException;
}
