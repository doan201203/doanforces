package com.doanforces.modules.auth.service;

import com.doanforces.common.enums.UserErrorCode;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.util.CustomUserDetails;
import com.doanforces.modules.auth.entity.RefreshToken;
import com.doanforces.modules.auth.repository.RefreshTokenRepository;
import com.doanforces.modules.user.entity.User;
import com.doanforces.modules.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class JWTService {

    private final JwtEncoder jwtEncoder;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${spring.jwt.expires}")
    private Long expiresTime;

    public JWTService(JwtEncoder jwtEncoder, UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository) {
        this.jwtEncoder = jwtEncoder;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public String generateAccessToken(CustomUserDetails user) {

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        JwtClaimsSet claimsSet = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plus(expiresTime, ChronoUnit.MINUTES))
                .subject(user.getId())
                .claims(stringObjectMap -> {
                    stringObjectMap.put("scope",
                            user.getAuthorities().stream()
                                    .map(x -> "ROLE_" + x.toString())
                                    .toList());
                })
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claimsSet)).getTokenValue();
    }

    @Transactional
    public String generateRefreshToken(CustomUserDetails user) {

        User user1 = userRepository.getReferenceById(user.getId());

        String token = UUID.randomUUID().toString();
        RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .expiresAt(Instant.now().plus(expiresTime, ChronoUnit.DAYS))
                .user(user1)
                .build();

        refreshTokenRepository.save(refreshToken);
        return token;
    }
}
