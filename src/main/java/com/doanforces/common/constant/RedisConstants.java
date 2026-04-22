package com.doanforces.common.constant;

import java.time.Duration;

public class RedisConstants {
    // === AUTHENTICATION ===
    public static final String AUTH_BLACKLIST_PREFIX = "auth:blacklist:";
    public static final String AUTH_REFRESH_TOKEN_PREFIX = "auth:refresh:";
    public static final String AUTH_EXCHANGE_CODE_PREFIX = "auth:exchange:code";
    public static final Duration AUTH_REFRESH_TTL = Duration.ofDays(7);

    // === BACKGROUND JOBS ===
    public static final String JOB_TESTCASE_PREFIX = "job:testcase:";
    public static final Duration JOB_STATUS_TTL = Duration.ofHours(2);

    // === CACHE KHÁC ===
    public static final String CACHE_PROBLEM_PREFIX = "cache:problem:";
}