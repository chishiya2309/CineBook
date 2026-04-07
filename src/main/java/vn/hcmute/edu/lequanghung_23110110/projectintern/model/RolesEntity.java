package vn.hcmute.edu.lequanghung_23110110.projectintern.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.RoleCode;

@Entity
@Table(name = "roles")
@Getter
@Setter
public class RolesEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", unique = true, nullable = false)
    @Enumerated(EnumType.STRING)
    private RoleCode code;

    @Column(name = "name", nullable = false)
    private String name;
}
