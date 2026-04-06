package vn.hcmute.edu.lequanghung_23110110.projectintern.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.UserStatus;

import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "users")
public class UsersEntity extends BaseEntity{
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password") //null đối với case OAuth2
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
    private String provider ;

    @Column(name = "provider_id")
    private String providerId; //ID từ Google OAuth2 (sub claim)

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private RolesEntity role;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", length = 255)
    private UserStatus status;

    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified;

    @Column(name = "secret_code", length = 255)
    private String secretCode;
}
