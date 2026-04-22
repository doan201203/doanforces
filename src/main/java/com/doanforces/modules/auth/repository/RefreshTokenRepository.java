package com.doanforces.modules.auth.repository;

import com.doanforces.modules.auth.entity.RefreshToken;
import com.doanforces.modules.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    Optional<RefreshToken> findByUserAndToken(User user, String token);

    Optional<RefreshToken> findByToken(String refreshToken);
}
