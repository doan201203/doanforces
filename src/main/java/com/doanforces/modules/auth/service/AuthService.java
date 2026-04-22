package com.doanforces.modules.auth.service;

import com.doanforces.common.enums.AuthErrorCode;
import com.doanforces.common.enums.UserErrorCode;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.util.CustomUserDetails;
import com.doanforces.modules.user.mapper.UserMapper;
import com.doanforces.modules.auth.dto.LoginRequest;
import com.doanforces.modules.auth.dto.LoginResponse;
import com.doanforces.modules.auth.dto.RegisterRequest;
import com.doanforces.modules.auth.repository.RefreshTokenRepository;
import com.doanforces.modules.user.dto.UserResponse;
import com.doanforces.modules.user.entity.Role;
import com.doanforces.modules.user.entity.User;
import com.doanforces.modules.auth.entity.UserCredential;
import com.doanforces.common.enums.UserRoleEnum;
import com.doanforces.modules.user.repository.RoleRepository;
import com.doanforces.modules.auth.repository.UserCredentialRepository;
import com.doanforces.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "AUTH-SERVICE")
public class AuthService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OTPService oTPService;
    private final RoleRepository roleRepository;
    private final UserCredentialRepository userCredentialRepository;
    private final JWTService jWTService;
    private final JwtDecoder jwtDecoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthCacheService authCacheService;

    @Transactional
    public UserResponse register(RegisterRequest request) {

        if (!Objects.equals(request.getPassword(), request.getConfirmPassword())) {
            throw new BusinessException(AuthErrorCode.UNAUTHORIZED);
        }

        Optional<User> user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getEmail());
        if (user.isPresent()) {
            if (!user.get().getActivated()) {
                oTPService.createAndSendOTP(user.get());
                return userMapper.toResponse(user.get());
            } else
                throw new BusinessException(UserErrorCode.USER_EXISTED);
        }

        Role role = roleRepository.findByRole(UserRoleEnum.USER);

        User newUser = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .activated(false)
                .roles(Set.of(role))
                .build();
        userRepository.save(newUser);

        var credential = UserCredential.builder()
                .user(newUser)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        userCredentialRepository.save(credential);

        oTPService.createAndSendOTP(newUser);
        return userMapper.toResponse(newUser);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                .orElseThrow(() -> new BusinessException(AuthErrorCode.UNAUTHORIZED));

        if (!user.getActivated()) throw new BusinessException(UserErrorCode.USER_INACTIVATED);

        var credential = userCredentialRepository.findByUser(user)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.UNAUTHORIZED));

        if (!passwordEncoder.matches(request.getPassword(), credential.getPasswordHash()))
            throw new BusinessException(AuthErrorCode.UNAUTHORIZED);

        CustomUserDetails userDetails = CustomUserDetails.fromUser(user);
        String refreshToken = jWTService.generateRefreshToken(userDetails);
        String accessToken = jWTService.generateAccessToken(userDetails);

        return new LoginResponse(userMapper.toResponse(user), accessToken, refreshToken);
    }

    @Transactional
    public LoginResponse login(String code) {

        var userId = String.valueOf(authCacheService.getExchangeCode(code));
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) throw new BusinessException(AuthErrorCode.TOKEN_INVALID);

        authCacheService.deleteExchangeCode(code);

        CustomUserDetails userDetails = CustomUserDetails.fromUser(user);

        return new LoginResponse(
                userMapper.toResponse(user),
                jWTService.generateAccessToken(userDetails),
                jWTService.generateRefreshToken(userDetails)
        );
    }

    @Transactional
    public LoginResponse refresh(String code) {

        var token = refreshTokenRepository.findByToken(code)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.RTOKEN_NOT_FOUND));
        if (token.isRevoked() || token.getExpiresAt().isBefore(Instant.now())) throw new BusinessException(AuthErrorCode.TOKEN_INVALID);

        User user = token.getUser();
        if (user == null) throw new BusinessException(AuthErrorCode.TOKEN_INVALID);

        token.setRevoked(true);
        refreshTokenRepository.save(token);

        CustomUserDetails userDetails = CustomUserDetails.fromUser(user);

        return new LoginResponse(
                userMapper.toResponse(user),
                jWTService.generateAccessToken(userDetails),
                jWTService.generateRefreshToken(userDetails)
        );
    }

    public void logout(String accessToken, String refreshToken) {

        log.info("Logout: {}", refreshToken);
        if (accessToken != null && accessToken.startsWith("Bearer ")) {

            String token = accessToken.substring(7);
            try {
                Jwt decode = jwtDecoder.decode(token);

                if (decode != null && decode.getExpiresAt() != null && decode.getExpiresAt().isAfter(Instant.now())
                        && StringUtils.hasText(decode.getId())) {

                    Duration duration = Duration.between(Instant.now(), decode.getExpiresAt());
                    authCacheService.blacklistTokenById(decode.getId(), duration.toMillis());
                }
            } catch (Exception e) {
                log.warn("Ignore invalid access token on logout: {}", e.getMessage());
            }
        }

        if (!ObjectUtils.isEmpty(refreshToken)) {

            var rToken = refreshTokenRepository.findByToken(refreshToken)
                    .orElseThrow(() -> new BusinessException(AuthErrorCode.RTOKEN_NOT_FOUND));

            rToken.setRevoked(true);
            refreshTokenRepository.save(rToken);
        }
    }

    public ResponseCookie createRefreshTokenCookie(String refreshToken) {
        return ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .sameSite("Lax")
                .secure(false)
                .path("/")
                .maxAge(Duration.ofDays(5))
                .build();
    }

}
