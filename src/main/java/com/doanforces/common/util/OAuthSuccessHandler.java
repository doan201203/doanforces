package com.doanforces.common.util;

import com.doanforces.common.constant.RedisConstants;
import com.doanforces.common.enums.UserErrorCode;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.service.BaseRedisService;
import com.doanforces.modules.user.repository.UserRepository;
import com.nimbusds.jose.util.Base64URL;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

@Component
@Slf4j(topic = "OAUTH-SUCCESS")
public class OAuthSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final BaseRedisService baseRedisService;

    @Value("${app.oauth2.success-redirect-url:http://localhost:3000/login}")
    private String successRedirectUrl;

    public OAuthSuccessHandler(UserRepository userRepository, BaseRedisService baseRedisService) {
        this.userRepository = userRepository;
        this.baseRedisService = baseRedisService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User user = (OAuth2User) authentication.getPrincipal();

        String email = user.getAttribute("email");
        var userDetails = userRepository.findByEmail(email).orElseThrow(()->new BusinessException(UserErrorCode.USER_NOT_FOUND));

        String code = Base64URL.encode(UUID.randomUUID().toString().getBytes()).toString();
        try {
            baseRedisService.set(
                    RedisConstants.AUTH_EXCHANGE_CODE_PREFIX + code,
                    userDetails.getId(),
                    Duration.ofMinutes(2)
            );
        } catch (Exception e) {
            log.error(e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to process OAuth login");
            return;
        }

        String encodedCode = URLEncoder.encode(code, StandardCharsets.UTF_8);
        response.sendRedirect(successRedirectUrl + "?code=" + encodedCode);
    }
}
