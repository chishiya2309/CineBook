package vn.hcmute.edu.lequanghung_23110110.projectintern.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.hcmute.edu.lequanghung_23110110.projectintern.model.UsersEntity;

public interface UserRepository extends JpaRepository<UsersEntity, Long> {
    UsersEntity findByEmail(String email);

    UsersEntity findBySecretCode(String secretCode);
}
