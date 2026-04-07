package vn.hcmute.edu.lequanghung_23110110.projectintern.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.RoleCode;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.UserProvider;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.UserStatus;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.CustomerRegisterRequest;
import vn.hcmute.edu.lequanghung_23110110.projectintern.exception.InvalidDataException;
import vn.hcmute.edu.lequanghung_23110110.projectintern.model.UsersEntity;
import vn.hcmute.edu.lequanghung_23110110.projectintern.repository.RoleRepository;
import vn.hcmute.edu.lequanghung_23110110.projectintern.repository.UserRepository;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.EmailService;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.UserService;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final EmailService emailService;
    private final RedisTemplate<String, String> redisTemplate;

    private static final String EMAIL_VERIFY_PREFIX = "email_verify:";
    private static final long VERIFICATION_TTL_MINUTES = 30;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerCustomer(CustomerRegisterRequest req) {
        log.info("Registering new customer with email: {}", req.getEmail());

        UsersEntity userByEmail = userRepository.findByEmail(req.getEmail());
        if (userByEmail != null) {
            throw new InvalidDataException("Email already exists");
        }

        UsersEntity user = new UsersEntity();
        user.setFullName(req.getFullName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setProvider(String.valueOf(UserProvider.LOCAL));
        user.setRole(roleRepository.findByCode(RoleCode.CUSTOMER));
        user.setStatus(UserStatus.NONE);
        user.setEmailVerified(false);

        userRepository.save(user);
        log.info("Customer registered successfully with email: {}", req.getEmail());

        // Lưu secretCode vào Redis với TTL 30 phút
        String secretCode = UUID.randomUUID().toString();
        String redisKey = EMAIL_VERIFY_PREFIX + secretCode;
        redisTemplate.opsForValue().set(redisKey, req.getEmail(), VERIFICATION_TTL_MINUTES, TimeUnit.MINUTES);
        log.info("Verification code stored in Redis with TTL {} minutes for email: {}", VERIFICATION_TTL_MINUTES, req.getEmail());

        emailService.emailVerification(req.getEmail(), req.getFullName(), secretCode);
    }

    @Override
    public void confirmEmail(String secretCode) {
        log.info("Confirming email with secret code");

        // Tra cứu email từ Redis bằng secretCode
        String redisKey = EMAIL_VERIFY_PREFIX + secretCode;
        String email = redisTemplate.opsForValue().get(redisKey);

        if (email == null) {
            log.error("Email confirmation failed: code expired or invalid");
            throw new InvalidDataException("Mã xác thực không hợp lệ hoặc đã hết hạn. Vui lòng yêu cầu gửi lại email xác thực.");
        }

        UsersEntity user = userRepository.findByEmail(email);
        if (user == null) {
            log.error("User not found for email: {}", email);
            throw new InvalidDataException("Không tìm thấy tài khoản với email này.");
        }

        user.setEmailVerified(true);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        // Xóa key trong Redis sau khi xác nhận thành công
        redisTemplate.delete(redisKey);
        log.info("Email confirmed successfully for user: {}", email);
    }
}

