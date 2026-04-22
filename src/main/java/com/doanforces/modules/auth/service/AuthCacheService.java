package com.doanforces.modules.auth.service;

import com.doanforces.common.constant.RedisConstants;
import com.doanforces.common.service.BaseRedisService;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class AuthCacheService {
    private final BaseRedisService baseRedisService;

    public AuthCacheService(BaseRedisService baseRedisService) {
        this.baseRedisService = baseRedisService;
    }

    public void blacklistTokenById(String jwtId, long remainingExpirationMillis) {
        String key = RedisConstants.AUTH_BLACKLIST_PREFIX + jwtId;
        baseRedisService.set(key, "revoked", Duration.ofMillis(remainingExpirationMillis));
    }

    public boolean isTokenBlacklistedById(String jwtId) {
        String key = RedisConstants.AUTH_BLACKLIST_PREFIX + jwtId;
        return baseRedisService.get(key, String.class) != null;
    }

    public String getExchangeCode(String code) {
        String key = RedisConstants.AUTH_EXCHANGE_CODE_PREFIX + code;
        return baseRedisService.get(key, String.class);
    }

    public void deleteExchangeCode(String code) {
        String key = RedisConstants.AUTH_EXCHANGE_CODE_PREFIX + code;
        baseRedisService.delete(key);
    }
}
