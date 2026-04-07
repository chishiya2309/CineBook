package vn.hcmute.edu.lequanghung_23110110.projectintern.service;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.RoleCode;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.UserStatus;
import vn.hcmute.edu.lequanghung_23110110.projectintern.model.UsersEntity;
import vn.hcmute.edu.lequanghung_23110110.projectintern.repository.UserRepository;

@Service
public record UserServiceDetail(UserRepository userRepository) {

    public UserDetailsService userServiceDetail() {
        return email -> {
            UsersEntity user = userRepository.findByEmail(email);
            if (user == null) {
                throw new UsernameNotFoundException("User not found with email: " + email);
            }

            RoleCode roleCode = user.getRole() != null ? user.getRole().getCode() : RoleCode.CUSTOMER;
            String authority = "ROLE_" + roleCode.name();
            String password = user.getPassword();
            boolean enabled = Boolean.TRUE.equals(user.getEmailVerified()) && user.getStatus() == UserStatus.ACTIVE;

            return User.withUsername(user.getEmail())
                    .password(password)
                    .authorities(new SimpleGrantedAuthority(authority))
                    .accountExpired(false)
                    .accountLocked(user.getStatus() == UserStatus.INACTIVE)
                    .credentialsExpired(false)
                    .disabled(!enabled)
                    .build();
        };
    }
}