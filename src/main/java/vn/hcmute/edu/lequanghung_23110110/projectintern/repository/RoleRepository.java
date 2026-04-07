package vn.hcmute.edu.lequanghung_23110110.projectintern.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.hcmute.edu.lequanghung_23110110.projectintern.common.RoleCode;
import vn.hcmute.edu.lequanghung_23110110.projectintern.model.RolesEntity;

public interface RoleRepository extends JpaRepository<RolesEntity, Long> {
    RolesEntity findByCode(RoleCode code);
}
