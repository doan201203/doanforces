package com.doanforces.modules.user.repository;

import com.doanforces.modules.user.entity.User;
import com.doanforces.modules.auth.entity.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserCredentialRepository extends JpaRepository<UserCredential, String> {

    Optional<UserCredential> findByUser(User newUser);
}
