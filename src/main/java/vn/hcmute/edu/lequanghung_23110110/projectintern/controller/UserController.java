package vn.hcmute.edu.lequanghung_23110110.projectintern.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.CustomerRegisterRequest;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.SignInRequest;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.response.TokenResponse;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.AuthenticationService;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.UserService;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
@Slf4j
@Validated
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthenticationService authenticationService;

    @Operation(summary = "Register new customer", description = "Đăng ký tài khoản mới cho khách hàng")
    @PostMapping("/register")
    public ResponseEntity<Object> registerCustomer(@RequestBody @Valid CustomerRegisterRequest req) {
        log.info("Register new customer with email: {}", req.getEmail());
        Map<String, Object> result = new LinkedHashMap<>();
        userService.registerCustomer(req);
        result.put("status", HttpStatus.CREATED.value());
        result.put("message", "Customer registered successfully");
        result.put("data", "");

        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @Operation(summary = "Confirm email", description = "Xác nhận email của khách hàng bằng secret code")
    @GetMapping("/confirm-email")
    public void confirmEmail(@RequestParam String secretCode, HttpServletResponse response) throws Exception {
        log.info("Confirm email with secret code");
        try {
            userService.confirmEmail(secretCode);
            response.sendRedirect("http://localhost:5173/verification/success");
        } catch (Exception e) {
            log.error("Email confirmation failed with secret code: {}", secretCode, e);
            throw new RuntimeException("Invalid or expired email confirmation code");
        }
    }
}
