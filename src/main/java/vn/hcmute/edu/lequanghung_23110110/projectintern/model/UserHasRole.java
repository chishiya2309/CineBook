package vn.hcmute.edu.lequanghung_23110110.projectintern.model;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user_has_role")
public class UserHasRole extends BaseEntity<Long> implements Serializable {
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UsersEntity userId;

    @ManyToOne
    @JoinColumn(name = "role_id")
    private RolesEntity roleId;
}
