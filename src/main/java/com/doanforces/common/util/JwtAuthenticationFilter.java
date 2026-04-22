package com.doanforces.common.util;

import com.doanforces.common.constant.RedisConstants;
import com.doanforces.common.service.BaseRedisService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@Slf4j(topic = "JWT-FILTER")
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtDecoder jwtDecoder;
    private final BaseRedisService baseRedisService;

    public JwtAuthenticationFilter(JwtDecoder jwtDecoder, BaseRedisService baseRedisService) {
        this.jwtDecoder = jwtDecoder;
        this.baseRedisService = baseRedisService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/ws-judge") || path.startsWith("/auth/") || path.startsWith("/oauth2/")
                || path.startsWith("/api/ws-judge");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            try {

                var jwt = jwtDecoder.decode(token);
                if (StringUtils.hasText(jwt.getId()) && baseRedisService.get(
                    RedisConstants.AUTH_BLACKLIST_PREFIX + jwt.getId(), String.class) != null) {

                    log.warn("Revoked token used: {}", jwt.getId());
                    SecurityContextHolder.clearContext();
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token has been revoked");
                    return;
                }

                var claims = jwt.getClaims();
                Object rawScope = claims.get("scope");
                List<String> roles = rawScope instanceof List<?> list
                    ? list.stream().filter(String.class::isInstance).map(String.class::cast).toList()
                    : List.of();

                var authorities = roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();

                var user = new CustomUserDetails(
                        jwt.getSubject(),
                        true,
                        authorities);

                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user, null,
                        authorities);

                SecurityContextHolder.getContext().setAuthentication(auth);

            } catch (Exception e) {

                log.warn("Invalid JWT token: {}", e.getMessage());
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
