package vn.hcmute.edu.lequanghung_23110110.projectintern.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.UserStatus;

import java.io.Serializable;
import java.util.*;

@Getter
@Setter
@Entity
@Table(name = "users")
public class UsersEntity extends BaseEntity implements UserDetails, Serializable {
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password") // null đối với case OAuth2
    private String password;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "phone")
    private String phone;

    @Column(name = "date_of_birth")
    private Date dateOfBirth;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "provider") // nguồn đăng ký local hoặc google
    private String provider;

    @Column(name = "provider_id")
    private String providerId; // ID từ Google OAuth2 (sub claim)

    @OneToMany(mappedBy = "userId", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private Set<UserHasRole> roles = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 255)
    private UserStatus status;

    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified;

    @Override
    public @NonNull Collection<? extends GrantedAuthority> getAuthorities() {
        // 1. Get Role
        List<RolesEntity> roleList = roles.stream().map(UserHasRole::getRoleId).toList();

        // 2. Convert role enums to authority codes
        List<String> roleCodes = roleList.stream()
                .map(RolesEntity::getCode)
                .filter(Objects::nonNull)
                .map(Enum::name)
                .toList();

        // 3. Add role code to authority
        return roleCodes.stream().map(SimpleGrantedAuthority::new).toList();
    }

    @Override
    public @NonNull String getUsername() {
        return email;
    }

    @Override
    public @NonNull String getPassword() {
        return password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return UserStatus.ACTIVE.equals(status);
    }

    /**
     * Convenience method to get the first role
     * 
     * @return the first role from the user's roles set, or null if no roles
     */
    public RolesEntity getRole() {
        return roles.stream()
                .map(UserHasRole::getRoleId)
                .findFirst()
                .orElse(null);
    }

    /**
     * Convenience method to set a single role
     * 
     * @param role the role to set
     */
    public void setRole(RolesEntity role) {
        if (role == null) {
            roles.clear();
        } else {
            roles.clear();
            UserHasRole userHasRole = UserHasRole.builder()
                    .userId(this)
                    .roleId(role)
                    .build();
            roles.add(userHasRole);
        }
    }
}
