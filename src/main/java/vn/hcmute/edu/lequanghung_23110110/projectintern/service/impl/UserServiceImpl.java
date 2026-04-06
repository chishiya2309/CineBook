package vn.hcmute.edu.lequanghung_23110110.projectintern.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.UserProvider;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.UserStatus;
import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.CustomerRegisterRequest;
import vn.hcmute.edu.lequanghung_23110110.projectintern.exception.InvalidDataException;
import vn.hcmute.edu.lequanghung_23110110.projectintern.model.RolesEntity;
import vn.hcmute.edu.lequanghung_23110110.projectintern.model.UsersEntity;
import vn.hcmute.edu.lequanghung_23110110.projectintern.repository.RoleRepository;
import vn.hcmute.edu.lequanghung_23110110.projectintern.repository.UserRepository;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.EmailService;
import vn.hcmute.edu.lequanghung_23110110.projectintern.service.UserService;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final EmailService emailService;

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
        user.setRole(roleRepository.findByCode("CUS"));
        user.setStatus(UserStatus.NONE);
        user.setEmailVerified(false);
        String secretCode = UUID.randomUUID().toString();
        user.setSecretCode(secretCode);

        userRepository.save(user);
        log.info("Customer registered successfully with email: {}", req.getEmail());

        emailService.emailVerification(req.getEmail(), req.getFullName(), secretCode);
    }

    @Override
    public void confirmEmail(String secretCode) {
        log.info("Confirming email with secret code: {}", secretCode);
        UsersEntity user = userRepository.findBySecretCode(secretCode);
        if (user == null) {
            log.error("Email confirmation failed. Invalid secret code: {}", secretCode);
            throw new InvalidDataException("Invalid email confirmation code");
        }

        user.setEmailVerified(true);
        user.setStatus(UserStatus.ACTIVE);
        user.setSecretCode(null); // Xóa secret code sau khi xác nhận thành công
        userRepository.save(user);
        log.info("Email confirmed successfully for user with email: {}", user.getEmail());
    }
}
